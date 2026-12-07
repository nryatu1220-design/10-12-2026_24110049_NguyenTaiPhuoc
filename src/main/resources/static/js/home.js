/* Trang chủ: dùng GraphQL để lấy dữ liệu và render bằng AJAX */
$(function () {
  let current = null;   // categoryId đang lọc, null = tất cả

  const FIELDS = 'productId productName unitPrice discount quantity status images description category { categoryName }';

  async function loadCategories() {
    const d = await gql('{ categories { categoryId categoryName } }');
    const bar = $('#catBar').empty();
    const chip = (id, label) => $('<button type="button" class="chip"></button>')
      .text(label).attr('data-id', id ?? '').toggleClass('active', id === current);
    bar.append(chip(null, 'Tất cả'));
    d.categories.forEach(c => bar.append(chip(c.categoryId, c.categoryName)));
  }

  async function loadProducts() {
    const box = $('#products');
    try {
      let list;
      if (current) {
        const d = await gql(`query($id: ID!) { productsByCategory(categoryId: $id) { ${FIELDS} } }`, { id: current });
        list = d.productsByCategory;
      } else {
        const d = await gql(`{ productsByPriceAsc { ${FIELDS} } }`);
        list = d.productsByPriceAsc;
      }
      if (!list.length) {
        box.html('<div class="col-12"><div class="panel p-4 text-center text-muted">Category này chưa có sản phẩm nào.</div></div>');
        return;
      }
      box.html(list.map(card).join(''));
    } catch (e) {
      box.html('<div class="col-12"><div class="alert alert-danger mb-0">' + esc(errMsg(e)) + '</div></div>');
    }
  }

  function card(p) {
    const hasDiscount = p.discount > 0;
    const final = hasDiscount ? p.unitPrice * (100 - p.discount) / 100 : p.unitPrice;
    return `<div class="col-6 col-md-4 col-lg-3"><article class="pcard">
      <div class="pwrap">
        <img src="${imgUrl(p.images)}" alt="${esc(p.productName)}" loading="lazy">
        ${hasDiscount ? `<span class="tag">-${p.discount}%</span>` : ''}
      </div>
      <div class="body">
        <span class="cat">${esc(p.category ? p.category.categoryName : '')}</span>
        <span class="name">${esc(p.productName)}</span>
        <span class="price">${money(final)}${hasDiscount ? `<span class="old">${money(p.unitPrice)}</span>` : ''}</span>
        <span class="small ${p.status === 1 && p.quantity > 0 ? 'text-muted' : 'text-danger'}">${p.status === 1 && p.quantity > 0 ? 'Còn ' + p.quantity + ' sản phẩm' : 'Hết hàng'}</span>
      </div>
    </article></div>`;
  }

  $('#catBar').on('click', '.chip', function () {
    const id = $(this).attr('data-id');
    current = id === '' ? null : id;
    $('#catBar .chip').removeClass('active');
    $(this).addClass('active');
    loadProducts();
  });

  loadCategories().then(loadProducts).catch(e => notify(errMsg(e), 'danger'));
});

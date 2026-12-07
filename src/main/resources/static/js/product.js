/* Quản lý Product: CRUD + tìm kiếm + phân trang. Chọn REST hoặc GraphQL ở góc trên bên phải. */
$(function () {
  let mode = Mode.get();
  const state = { page: 0, size: 5, keyword: '' };
  const rows = {};
  const modal = new bootstrap.Modal(document.getElementById('formModal'));
  const F = 'productId productName quantity unitPrice discount images description status category { categoryId categoryName }';

  const api = {
    rest: {
      categories: () => rest({ url: '/api/category', type: 'GET' }),
      list: () => rest({ url: '/api/product/search', type: 'GET', data: { keyword: state.keyword, page: state.page, size: state.size } }),
      save(f) {
        const fd = new FormData();
        fd.append('productName', f.name);
        fd.append('unitPrice', f.price);
        fd.append('discount', f.discount);
        fd.append('quantity', f.quantity);
        fd.append('status', f.status);
        fd.append('description', f.desc);
        fd.append('categoryId', f.categoryId);
        if (f.file) fd.append('imageFile', f.file);
        if (f.id) {
          fd.append('productId', f.id);
          return rest({ url: '/api/product/updateProduct', type: 'PUT', data: fd, processData: false, contentType: false });
        }
        return rest({ url: '/api/product/addProduct', type: 'POST', data: fd, processData: false, contentType: false });
      },
      remove: id => rest({ url: '/api/product/deleteProduct?productId=' + encodeURIComponent(id), type: 'DELETE' })
    },
    graphql: {
      async categories() { return (await gql('{ categories { categoryId categoryName } }')).categories; },
      async list() {
        const d = await gql(`query($k: String, $p: Int, $s: Int) {
          productsPage(keyword: $k, page: $p, size: $s) { content { ${F} } totalElements totalPages number size } }`,
          { k: state.keyword, p: state.page, s: state.size });
        return d.productsPage;
      },
      async save(f) {
        const input = {
          productName: f.name, unitPrice: Number(f.price), discount: Number(f.discount),
          quantity: parseInt(f.quantity, 10), status: parseInt(f.status, 10),
          description: f.desc, categoryId: f.categoryId
        };
        if (f.file) input.images = await uploadFile(f.file);
        if (f.id) {
          input.productId = f.id;
          return gql('mutation($i: ProductInput!) { updateProduct(input: $i) { productId } }', { i: input });
        }
        return gql('mutation($i: ProductInput!) { createProduct(input: $i) { productId } }', { i: input });
      },
      remove: id => gql('mutation($id: ID!) { deleteProduct(id: $id) }', { id })
    }
  };

  async function loadCategories() {
    try {
      const list = await api[mode].categories();
      $('#p_category').html('<option value="" disabled selected>Chọn Category</option>' +
        list.map(c => `<option value="${c.categoryId}">${esc(c.categoryName)}</option>`).join(''));
    } catch (e) { notify(errMsg(e), 'danger'); }
  }

  async function load() {
    try {
      const p = await api[mode].list();
      if (p.content.length === 0 && p.number > 0) { state.page = p.number - 1; return load(); }
      Object.keys(rows).forEach(k => delete rows[k]);
      p.content.forEach(x => rows[x.productId] = x);
      $('#tbody').html(p.content.length ? p.content.map(x => `<tr>
        <td>${x.productId}</td>
        <td><img class="thumb" src="${imgUrl(x.images)}" alt=""></td>
        <td>${esc(x.productName)}</td>
        <td>${esc(x.category ? x.category.categoryName : '')}</td>
        <td class="text-end">${money(x.unitPrice)}</td>
        <td class="text-end">${x.discount}%</td>
        <td class="text-end">${x.quantity}</td>
        <td>${x.status === 1 ? '<span class="badge text-bg-success">Đang bán</span>' : '<span class="badge text-bg-secondary">Ngừng bán</span>'}</td>
        <td class="text-end text-nowrap">
          <button class="btn btn-sm btn-outline-secondary btn-edit" data-id="${x.productId}" aria-label="Sửa ${esc(x.productName)}"><i class="bi bi-pencil"></i></button>
          <button class="btn btn-sm btn-outline-danger btn-del" data-id="${x.productId}" aria-label="Xóa ${esc(x.productName)}"><i class="bi bi-trash"></i></button>
        </td></tr>`).join('')
        : '<tr><td colspan="9" class="text-center text-muted py-4">Không có sản phẩm nào. Bấm “Thêm sản phẩm” để tạo mới.</td></tr>');
      $('#total').text(p.totalElements);
      renderPager($('#pager'), p.number, p.totalPages, pg => { state.page = pg; load(); });
    } catch (e) { notify(errMsg(e), 'danger'); }
  }

  function openForm(x) {
    $('#formTitle').text(x ? 'Sửa sản phẩm' : 'Thêm sản phẩm');
    $('#p_id').val(x ? x.productId : '');
    $('#p_name').val(x ? x.productName : '');
    $('#p_category').val(x && x.category ? x.category.categoryId : '');
    $('#p_price').val(x ? x.unitPrice : '');
    $('#p_discount').val(x ? x.discount : 0);
    $('#p_quantity').val(x ? x.quantity : 0);
    $('#p_status').val(x ? x.status : 1);
    $('#p_desc').val(x ? x.description : '');
    $('#p_file').val('');
    $('#p_preview').toggleClass('d-none', !(x && x.images)).attr('src', x ? imgUrl(x.images) : '');
    modal.show();
  }

  $('#btnAdd').on('click', () => openForm(null));
  $('#tbody').on('click', '.btn-edit', function () { openForm(rows[$(this).data('id')]); });
  $('#tbody').on('click', '.btn-del', async function () {
    const x = rows[$(this).data('id')];
    if (!confirm(`Xóa sản phẩm “${x.productName}”?`)) return;
    try { await api[mode].remove(x.productId); notify('Đã xóa sản phẩm'); load(); }
    catch (e) { notify(errMsg(e), 'danger'); }
  });

  $('#p_file').on('change', function () {
    const f = this.files[0];
    $('#p_preview').toggleClass('d-none', !f);
    if (f) $('#p_preview').attr('src', URL.createObjectURL(f));
  });

  $('#prodForm').on('submit', async function (e) {
    e.preventDefault();
    const f = {
      id: $('#p_id').val(), name: $('#p_name').val().trim(), categoryId: $('#p_category').val(),
      price: $('#p_price').val(), discount: $('#p_discount').val() || 0, quantity: $('#p_quantity').val() || 0,
      status: $('#p_status').val(), desc: $('#p_desc').val().trim(), file: $('#p_file')[0].files[0]
    };
    if (!f.name) return notify('Tên sản phẩm không được để trống', 'warning');
    if (!f.categoryId) return notify('Vui lòng chọn Category', 'warning');
    if (f.price === '' || Number(f.price) < 0) return notify('Đơn giá không hợp lệ', 'warning');
    try {
      await api[mode].save(f);
      modal.hide();
      notify(f.id ? 'Đã cập nhật sản phẩm' : 'Đã thêm sản phẩm');
      if (!f.id) state.page = 0;
      load();
    } catch (err) { notify(errMsg(err), 'danger'); }
  });

  $('#searchForm').on('submit', function (e) { e.preventDefault(); state.keyword = $('#keyword').val().trim(); state.page = 0; load(); });

  function syncMode() {
    $('input[name=apiMode][value=' + mode + ']').prop('checked', true);
    $('#modeLabel').text(mode === 'rest' ? 'REST' : 'GraphQL');
  }
  $('input[name=apiMode]').on('change', function () { mode = this.value; Mode.set(mode); syncMode(); state.page = 0; loadCategories(); load(); });

  syncMode();
  loadCategories();
  load();
});

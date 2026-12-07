/* Quản lý Category: CRUD + tìm kiếm + phân trang. Chọn REST hoặc GraphQL ở góc trên bên phải. */
$(function () {
  let mode = Mode.get();
  const state = { page: 0, size: 5, keyword: '' };
  const rows = {};
  const modal = new bootstrap.Modal(document.getElementById('formModal'));
  const F = 'categoryId categoryName icon';

  const api = {
    rest: {
      list: () => rest({ url: '/api/category/search', type: 'GET', data: { keyword: state.keyword, page: state.page, size: state.size } }),
      save(f) {
        const fd = new FormData();
        fd.append('categoryName', f.name);
        if (f.file) fd.append('icon', f.file);
        if (f.id) {
          fd.append('categoryId', f.id);
          return rest({ url: '/api/category/updateCategory', type: 'PUT', data: fd, processData: false, contentType: false });
        }
        return rest({ url: '/api/category/addCategory', type: 'POST', data: fd, processData: false, contentType: false });
      },
      remove: id => rest({ url: '/api/category/deleteCategory?categoryId=' + encodeURIComponent(id), type: 'DELETE' })
    },
    graphql: {
      async list() {
        const d = await gql(`query($k: String, $p: Int, $s: Int) {
          categoriesPage(keyword: $k, page: $p, size: $s) { content { ${F} } totalElements totalPages number size } }`,
          { k: state.keyword, p: state.page, s: state.size });
        return d.categoriesPage;
      },
      async save(f) {
        const input = { categoryName: f.name };
        if (f.file) input.icon = await uploadFile(f.file);
        if (f.id) {
          input.categoryId = f.id;
          return gql('mutation($i: CategoryInput!) { updateCategory(input: $i) { categoryId } }', { i: input });
        }
        return gql('mutation($i: CategoryInput!) { createCategory(input: $i) { categoryId } }', { i: input });
      },
      remove: id => gql('mutation($id: ID!) { deleteCategory(id: $id) }', { id })
    }
  };

  async function load() {
    try {
      const p = await api[mode].list();
      if (p.content.length === 0 && p.number > 0) { state.page = p.number - 1; return load(); }
      Object.keys(rows).forEach(k => delete rows[k]);
      p.content.forEach(c => rows[c.categoryId] = c);
      $('#tbody').html(p.content.length ? p.content.map(c => `<tr>
        <td>${c.categoryId}</td>
        <td><img class="thumb" src="${imgUrl(c.icon)}" alt=""></td>
        <td>${esc(c.categoryName)}</td>
        <td class="text-end text-nowrap">
          <button class="btn btn-sm btn-outline-secondary btn-edit" data-id="${c.categoryId}" aria-label="Sửa ${esc(c.categoryName)}"><i class="bi bi-pencil"></i></button>
          <button class="btn btn-sm btn-outline-danger btn-del" data-id="${c.categoryId}" aria-label="Xóa ${esc(c.categoryName)}"><i class="bi bi-trash"></i></button>
        </td></tr>`).join('')
        : '<tr><td colspan="4" class="text-center text-muted py-4">Không có Category nào. Bấm “Thêm Category” để tạo mới.</td></tr>');
      $('#total').text(p.totalElements);
      renderPager($('#pager'), p.number, p.totalPages, pg => { state.page = pg; load(); });
    } catch (e) { notify(errMsg(e), 'danger'); }
  }

  function openForm(c) {
    $('#formTitle').text(c ? 'Sửa Category' : 'Thêm Category');
    $('#c_id').val(c ? c.categoryId : '');
    $('#c_name').val(c ? c.categoryName : '');
    $('#c_file').val('');
    $('#c_preview').toggleClass('d-none', !(c && c.icon)).attr('src', c ? imgUrl(c.icon) : '');
    modal.show();
  }

  $('#btnAdd').on('click', () => openForm(null));
  $('#tbody').on('click', '.btn-edit', function () { openForm(rows[$(this).data('id')]); });
  $('#tbody').on('click', '.btn-del', async function () {
    const c = rows[$(this).data('id')];
    if (!confirm(`Xóa Category “${c.categoryName}”? Các sản phẩm thuộc Category này cũng sẽ bị xóa.`)) return;
    try { await api[mode].remove(c.categoryId); notify('Đã xóa Category'); load(); }
    catch (e) { notify(errMsg(e), 'danger'); }
  });

  $('#c_file').on('change', function () {
    const f = this.files[0];
    $('#c_preview').toggleClass('d-none', !f);
    if (f) $('#c_preview').attr('src', URL.createObjectURL(f));
  });

  $('#catForm').on('submit', async function (e) {
    e.preventDefault();
    const f = { id: $('#c_id').val(), name: $('#c_name').val().trim(), file: $('#c_file')[0].files[0] };
    if (!f.name) return notify('Tên Category không được để trống', 'warning');
    try {
      await api[mode].save(f);
      modal.hide();
      notify(f.id ? 'Đã cập nhật Category' : 'Đã thêm Category');
      if (!f.id) state.page = 0;
      load();
    } catch (err) { notify(errMsg(err), 'danger'); }
  });

  $('#searchForm').on('submit', function (e) { e.preventDefault(); state.keyword = $('#keyword').val().trim(); state.page = 0; load(); });

  function syncMode() {
    $('input[name=apiMode][value=' + mode + ']').prop('checked', true);
    $('#modeLabel').text(mode === 'rest' ? 'REST' : 'GraphQL');
  }
  $('input[name=apiMode]').on('change', function () { mode = this.value; Mode.set(mode); syncMode(); state.page = 0; load(); });

  syncMode();
  load();
});

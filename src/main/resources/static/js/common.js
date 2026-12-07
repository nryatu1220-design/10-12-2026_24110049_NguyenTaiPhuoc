/* Tiện ích dùng chung cho mọi trang */
const PLACEHOLDER = 'data:image/svg+xml;utf8,' + encodeURIComponent(
  '<svg xmlns="http://www.w3.org/2000/svg" width="240" height="180"><rect width="100%" height="100%" fill="#dfe5ea"/>' +
  '<text x="50%" y="50%" fill="#6b7886" font-family="sans-serif" font-size="16" text-anchor="middle" dy=".3em">Chưa có ảnh</text></svg>');

const imgUrl = n => n ? '/images/' + encodeURIComponent(n) : PLACEHOLDER;
const esc = s => String(s ?? '').replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
const money = n => new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(n || 0);

function errMsg(e) {
  if (e instanceof Error) return e.message;
  if (e && e.responseJSON && e.responseJSON.message) return e.responseJSON.message;
  if (e && e.status === 0) return 'Không kết nối được máy chủ';
  if (e && e.statusText) return e.statusText;
  return String(e);
}

function notify(msg, type = 'success') {
  const el = $('<div role="alert" class="alert shadow position-fixed top-0 end-0 m-3"></div>')
    .addClass('alert-' + type).css('z-index', 2000).text(msg);
  $('body').append(el);
  setTimeout(() => el.fadeOut(300, () => el.remove()), 2800);
}

/** Gọi GraphQL endpoint duy nhất /graphql */
async function gql(query, variables = {}) {
  let res;
  try {
    res = await $.ajax({
      url: '/graphql', type: 'POST', contentType: 'application/json', dataType: 'json',
      data: JSON.stringify({ query, variables })
    });
  } catch (xhr) { throw new Error(errMsg(xhr)); }
  if (res.errors && res.errors.length) throw new Error(res.errors[0].message);
  return res.data;
}

/** Gọi REST trả về { status, message, body } và ném lỗi có thông điệp rõ ràng */
async function rest(opts) {
  try {
    const r = await $.ajax(opts);
    return r.body;
  } catch (xhr) { throw new Error(errMsg(xhr)); }
}

/** Upload ảnh (dùng cho GraphQL vì GraphQL không nhận file) -> trả về tên file */
function uploadFile(file) {
  const fd = new FormData();
  fd.append('file', file);
  return rest({ url: '/api/files/upload', type: 'POST', data: fd, processData: false, contentType: false });
}

function renderPager($ul, number, totalPages, go) {
  $ul.empty();
  if (totalPages <= 1) return;
  const add = (label, page, disabled, active) => {
    const li = $('<li class="page-item"><a class="page-link" href="#"></a></li>');
    li.find('a').html(label);
    if (disabled) li.addClass('disabled');
    if (active) li.addClass('active');
    if (!disabled && !active) li.on('click', e => { e.preventDefault(); go(page); });
    $ul.append(li);
  };
  add('&laquo;', number - 1, number === 0, false);
  for (let i = 0; i < totalPages; i++) {
    if (i === 0 || i === totalPages - 1 || Math.abs(i - number) <= 2) add(i + 1, i, false, i === number);
    else if (Math.abs(i - number) === 3) add('&hellip;', i, true, false);
  }
  add('&raquo;', number + 1, number >= totalPages - 1, false);
}

/** Lưu lựa chọn REST / GraphQL của trang quản lý */
const Mode = {
  get() { try { return localStorage.getItem('apiMode') || 'rest'; } catch (e) { return 'rest'; } },
  set(m) { try { localStorage.setItem('apiMode', m); } catch (e) { /* bỏ qua */ } }
};

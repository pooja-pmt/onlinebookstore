// ============================================================
// ONLINE BOOKSTORE — app.js
// Single-page navigation with REST API calls to Spring backend
// ============================================================

// ── State ─────────────────────────────────────────────────────
const state = {
  cartCount:    0,
  currentUser:  null,
  currentBookId: null,
};

// ── DOM Refs ──────────────────────────────────────────────────
const pages      = document.querySelectorAll('.page');
const cartBadge  = document.getElementById('cart-count');
const toastEl    = document.getElementById('toast');
let toastTimeout;

// ── Navigation ────────────────────────────────────────────────
function showPage(id) {
  pages.forEach(p => p.classList.remove('active'));
  const target = document.getElementById(id);
  if (target) {
    target.classList.add('active');
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
}

// ── Toast notifications ────────────────────────────────────────
function toast(msg, type = 'default') {
  clearTimeout(toastTimeout);
  toastEl.textContent = msg;
  toastEl.className   = 'show ' + type;
  toastTimeout = setTimeout(() => toastEl.className = '', 3000);
}

// ── Helpers ────────────────────────────────────────────────────
function fmt(price) {
  return '$' + parseFloat(price).toFixed(2);
}

function renderStars(rating) {
  const r = Math.round(rating);
  return Array.from({length: 5}, (_, i) =>
    `<span class="star ${i < r ? '' : 'empty'}">★</span>`
  ).join('');
}

function coverDiv(title, genre = '', small = false) {
  const cls = small ? 'cart-item-cover' : 'book-cover';
  if (small) {
    return `<div class="${cls}"><span>${title}</span></div>`;
  }
  return `
    <div class="${cls}">
      <div class="cover-title">${title}</div>
      ${genre ? `<span class="genre-tag">${genre}</span>` : ''}
    </div>`;
}

// ── Cart Count ─────────────────────────────────────────────────
async function refreshCartCount() {
  try {
    const res  = await fetch('/cart');
    const data = await res.json();
    state.cartCount = data.count || 0;
    cartBadge.textContent = state.cartCount;
  } catch {}
}

// ══════════════════════════════════════════════════════════════
// PAGE: HOME
// ══════════════════════════════════════════════════════════════

async function loadHome(query = '', genre = '') {
  showPage('page-home');
  const grid = document.getElementById('books-grid');
  grid.innerHTML = '<div class="loader"><div class="spinner"></div></div>';

  try {
    const params = new URLSearchParams();
    if (query) params.append('q', query);
    if (genre && genre !== 'All') params.append('genre', genre);

    const res   = await fetch(`/books?${params}`);
    const books = await res.json();

    if (books.length === 0) {
      grid.innerHTML = `<div class="empty-state"><div class="icon">📚</div><p>No books found. Try a different search.</p></div>`;
      return;
    }

    grid.innerHTML = books.map(b => `
      <div class="book-card" onclick="loadBookDetail(${b.id})">
        ${coverDiv(b.title, b.genre)}
        <div class="book-info">
          <div class="book-title">${b.title}</div>
          <div class="book-author">${b.author}</div>
          <div class="book-price">${fmt(b.price)}</div>
        </div>
      </div>
    `).join('');
  } catch (e) {
    grid.innerHTML = `<div class="empty-state"><div class="icon">⚠️</div><p>Failed to load books. Is the server running?</p></div>`;
  }
}

async function loadGenres() {
  try {
    const res    = await fetch('/books/genres/list');
    const genres = await res.json();
    const bar    = document.getElementById('genre-bar');
    bar.innerHTML = ['All', ...genres].map(g => `
      <button class="genre-pill ${g === 'All' ? 'active' : ''}"
              onclick="filterByGenre('${g}', this)">${g}</button>
    `).join('');
  } catch {}
}

function filterByGenre(genre, el) {
  document.querySelectorAll('.genre-pill').forEach(p => p.classList.remove('active'));
  el.classList.add('active');
  loadHome('', genre === 'All' ? '' : genre);
}

document.getElementById('search-btn').addEventListener('click', () => {
  const q = document.getElementById('search-input').value.trim();
  loadHome(q);
});
document.getElementById('search-input').addEventListener('keydown', e => {
  if (e.key === 'Enter') document.getElementById('search-btn').click();
});

// ══════════════════════════════════════════════════════════════
// PAGE: BOOK DETAIL
// ══════════════════════════════════════════════════════════════

async function loadBookDetail(id) {
  state.currentBookId = id;
  showPage('page-detail');
  const container = document.getElementById('detail-container');
  container.innerHTML = '<div class="loader"><div class="spinner"></div></div>';

  try {
    const res  = await fetch(`/books/${id}`);
    const data = await res.json();
    const b    = data.book;
    const avg  = data.avgRating;

    container.innerHTML = `
      <div class="book-detail">
        <div>
          ${coverDiv(b.title, b.genre)}
        </div>
        <div class="detail-info">
          <span class="badge">${b.genre || 'Book'}</span>
          <h1>${b.title}</h1>
          <div class="author">by ${b.author}</div>
          <div class="stars">${renderStars(avg)} <small style="margin-left:.5rem;color:var(--text-muted)">${avg > 0 ? avg.toFixed(1) + '/5' : 'No ratings yet'}</small></div>
          <div class="detail-price">${fmt(b.price)}</div>
          <p class="detail-desc">${b.description || 'No description available.'}</p>
          <div style="display:flex;gap:1rem;flex-wrap:wrap">
            <button class="btn btn-primary" onclick="addToCart(${b.id})">
              🛒 Add to Cart
            </button>
            <button class="btn btn-outline" onclick="loadHome()">← Back</button>
          </div>
          <p style="margin-top:1rem;font-size:.85rem;color:var(--text-muted)">
            ${b.stock > 0 ? `✅ In Stock (${b.stock} left)` : '❌ Out of Stock'}
          </p>
        </div>
      </div>
    `;

    // Load reviews
    loadReviews(id);
  } catch {
    container.innerHTML = `<div class="empty-state"><div class="icon">⚠️</div><p>Failed to load book details.</p></div>`;
  }
}

async function loadReviews(bookId) {
  try {
    const res     = await fetch(`/books/${bookId}/reviews`);
    const reviews = await res.json();
    const section = document.getElementById('reviews-section');

    const username = state.currentUser || '';

    section.innerHTML = `
      <h2 style="font-family:'Playfair Display',serif;margin-bottom:1.5rem;color:var(--brown)">
        Reader Reviews
      </h2>

      <div id="reviews-list">
        ${reviews.length === 0
          ? '<p style="color:var(--text-muted)">No reviews yet. Be the first!</p>'
          : reviews.map(r => `
              <div class="review-card">
                <div class="review-header">
                  <span class="review-user">@${r.username}</span>
                  <span class="review-date">${new Date(r.createdAt).toLocaleDateString()}</span>
                </div>
                <div class="stars">${renderStars(r.rating)}</div>
                <p class="review-comment">${r.comment}</p>
              </div>`).join('')}
      </div>

      <div style="margin-top:2rem;background:var(--white);border-radius:8px;padding:1.5rem;box-shadow:0 2px 8px rgba(61,43,31,.10)">
        <h3 style="font-family:'Playfair Display',serif;margin-bottom:1rem">Leave a Review</h3>
        <div class="form-group">
          <label>Name</label>
          <input id="rv-name" type="text" value="${username}" placeholder="Your name">
        </div>
        <div class="form-group">
          <label>Rating</label>
          <select id="rv-rating" style="width:100%;padding:.7rem 1rem;border:1.5px solid var(--cream-dark);border-radius:6px;background:var(--cream);font-size:.95rem">
            <option value="5">★★★★★ Excellent</option>
            <option value="4">★★★★☆ Good</option>
            <option value="3">★★★☆☆ Average</option>
            <option value="2">★★☆☆☆ Poor</option>
            <option value="1">★☆☆☆☆ Terrible</option>
          </select>
        </div>
        <div class="form-group">
          <label>Comment</label>
          <textarea id="rv-comment" rows="3" placeholder="Share your thoughts..."
            style="width:100%;padding:.7rem 1rem;border:1.5px solid var(--cream-dark);border-radius:6px;background:var(--cream);font-size:.95rem;resize:vertical"></textarea>
        </div>
        <button class="btn btn-primary btn-sm" onclick="submitReview(${bookId})">Submit Review</button>
      </div>
    `;
  } catch {}
}

async function submitReview(bookId) {
  const username = document.getElementById('rv-name').value.trim() || 'Anonymous';
  const rating   = parseInt(document.getElementById('rv-rating').value);
  const comment  = document.getElementById('rv-comment').value.trim();

  if (!comment) { toast('Please write a comment.', 'error'); return; }

  try {
    await fetch(`/books/${bookId}/reviews`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, rating, comment })
    });
    toast('Review submitted! Thank you.', 'success');
    loadReviews(bookId);
  } catch {
    toast('Failed to submit review.', 'error');
  }
}

// ══════════════════════════════════════════════════════════════
// CART
// ══════════════════════════════════════════════════════════════

async function addToCart(bookId) {
  try {
    const res  = await fetch('/cart', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ bookId, quantity: 1 })
    });
    const data = await res.json();
    if (!res.ok) { toast(data.error || 'Failed to add.', 'error'); return; }

    state.cartCount = data.cartCount;
    cartBadge.textContent = state.cartCount;
    toast('Added to cart! 🛒', 'success');
  } catch {
    toast('Failed to add to cart.', 'error');
  }
}

async function loadCart() {
  showPage('page-cart');
  const itemsEl = document.getElementById('cart-items');
  const totalEl = document.getElementById('cart-total');
  const subtEl  = document.getElementById('cart-subtotal');
  itemsEl.innerHTML = '<div class="loader"><div class="spinner"></div></div>';

  try {
    const res  = await fetch('/cart');
    const data = await res.json();
    const items = data.items;

    if (items.length === 0) {
      itemsEl.innerHTML = `<div class="empty-state"><div class="icon">🛒</div><p>Your cart is empty.<br><a onclick="loadHome()" style="color:var(--amber);cursor:pointer;font-weight:700">Browse books →</a></p></div>`;
      subtEl.textContent = '$0.00';
      totalEl.textContent = '$0.00';
      return;
    }

    itemsEl.innerHTML = items.map(item => {
      const book = item.book;
      return `
        <div class="cart-item">
          ${coverDiv(book.title, '', true)}
          <div class="cart-item-details">
            <div class="cart-item-title">${book.title}</div>
            <div class="cart-item-author">by ${book.author}</div>
            <div class="cart-item-qty">Qty: ${item.quantity}</div>
          </div>
          <div class="cart-item-right">
            <div class="cart-item-price">${fmt(item.lineTotal)}</div>
            <button class="btn btn-danger btn-sm" onclick="removeFromCart(${item.id})">Remove</button>
          </div>
        </div>`;
    }).join('');

    subtEl.textContent  = fmt(data.total);
    totalEl.textContent = fmt(data.total);
  } catch {
    itemsEl.innerHTML = `<div class="empty-state"><div class="icon">⚠️</div><p>Failed to load cart.</p></div>`;
  }
}

async function removeFromCart(cartItemId) {
  try {
    const res  = await fetch(`/cart/${cartItemId}`, { method: 'DELETE' });
    const data = await res.json();
    state.cartCount = data.cartCount;
    cartBadge.textContent = state.cartCount;
    toast('Item removed.', 'default');
    loadCart();
  } catch {
    toast('Failed to remove item.', 'error');
  }
}

// ══════════════════════════════════════════════════════════════
// CHECKOUT
// ══════════════════════════════════════════════════════════════

async function checkout() {
  const btn = document.getElementById('checkout-btn');
  btn.disabled = true;
  btn.textContent = 'Processing…';

  try {
    const res  = await fetch('/checkout', { method: 'POST' });
    const data = await res.json();

    if (!res.ok) {
      toast(data.error || 'Checkout failed.', 'error');
      btn.disabled = false;
      btn.textContent = 'Place Order';
      return;
    }

    // Update cart count
    state.cartCount = 0;
    cartBadge.textContent = 0;

    // Show confirmation
    showPage('page-confirmation');
    document.getElementById('confirm-order-id').textContent = '#' + data.orderId;
    document.getElementById('confirm-total').textContent     = fmt(data.total);
  } catch {
    toast('Checkout failed. Please try again.', 'error');
    btn.disabled = false;
    btn.textContent = 'Place Order';
  }
}

// ══════════════════════════════════════════════════════════════
// AUTH
// ══════════════════════════════════════════════════════════════

function openAuthModal(mode) {
  document.getElementById('auth-modal').classList.add('open');
  switchAuthMode(mode);
}
function closeAuthModal() {
  document.getElementById('auth-modal').classList.remove('open');
  document.getElementById('auth-error').textContent = '';
}

function switchAuthMode(mode) {
  const isLogin = mode === 'login';
  document.getElementById('auth-modal-title').textContent   = isLogin ? 'Sign In' : 'Create Account';
  document.getElementById('auth-submit-btn').textContent    = isLogin ? 'Sign In' : 'Create Account';
  document.getElementById('auth-switch-text').innerHTML     = isLogin
    ? `Don't have an account? <a onclick="switchAuthMode('signup')">Sign up</a>`
    : `Already have an account? <a onclick="switchAuthMode('login')">Sign in</a>`;
  document.getElementById('auth-email-group').style.display = isLogin ? 'none' : 'block';
  document.getElementById('auth-modal').dataset.mode = mode;
}

async function submitAuth() {
  const mode     = document.getElementById('auth-modal').dataset.mode;
  const username = document.getElementById('auth-username').value.trim();
  const email    = document.getElementById('auth-email').value.trim();
  const password = document.getElementById('auth-password').value;
  const errorEl  = document.getElementById('auth-error');

  errorEl.textContent = '';

  try {
    const body = mode === 'login'
      ? { username, password }
      : { username, email, password };

    const res  = await fetch(`/auth/${mode}`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body)
    });
    const data = await res.json();

    if (!res.ok) { errorEl.textContent = data.error; return; }

    state.currentUser = data.username;
    updateAuthUI(data.username);
    closeAuthModal();
    toast(`Welcome, ${data.username}! 👋`, 'success');
  } catch {
    errorEl.textContent = 'Network error. Is the server running?';
  }
}

function updateAuthUI(username) {
  const loginBtn  = document.getElementById('nav-login-btn');
  const signupBtn = document.getElementById('nav-signup-btn');
  const userInfo  = document.getElementById('nav-user-info');
  const userLabel = document.getElementById('nav-username-label');

  if (username) {
    loginBtn.style.display  = 'none';
    signupBtn.style.display = 'none';
    userInfo.style.display  = 'flex';
    userLabel.textContent   = username;
  } else {
    loginBtn.style.display  = '';
    signupBtn.style.display = '';
    userInfo.style.display  = 'none';
  }
}

async function logout() {
  await fetch('/auth/logout', { method: 'POST' });
  state.currentUser = null;
  updateAuthUI(null);
  toast('Logged out.', 'default');
}

async function checkSession() {
  try {
    const res  = await fetch('/auth/me');
    const data = await res.json();
    if (data.loggedIn) {
      state.currentUser = data.username;
      updateAuthUI(data.username);
    }
  } catch {}
}

// ══════════════════════════════════════════════════════════════
// BOOT
// ══════════════════════════════════════════════════════════════

(async function init() {
  await checkSession();
  await refreshCartCount();
  await loadGenres();
  loadHome();
})();

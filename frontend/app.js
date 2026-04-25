// Initialize Lucide icons
lucide.createIcons();

// Theme Management
function toggleTheme() {
    const html = document.documentElement;
    const currentTheme = html.getAttribute('data-theme');
    const newTheme = currentTheme === 'dark' ? 'light' : 'dark';
    
    html.setAttribute('data-theme', newTheme);
    localStorage.setItem('theme', newTheme);
    
    const icon = document.getElementById('theme-icon');
    icon.setAttribute('data-lucide', newTheme === 'dark' ? 'sun' : 'moon');
    lucide.createIcons();
    
    showToast(`Switched to ${newTheme} mode`);
}

// Load saved theme
const savedTheme = localStorage.getItem('theme') || 'dark';
document.documentElement.setAttribute('data-theme', savedTheme);
document.addEventListener('DOMContentLoaded', () => {
    const icon = document.getElementById('theme-icon');
    if (icon) {
        icon.setAttribute('data-lucide', savedTheme === 'dark' ? 'sun' : 'moon');
        lucide.createIcons();
    }
});

// State management
let products = [
    { id: '9CFB3F30', name: 'Samsung Galaxy S24', price: 79999, category: 'ELECTRONICS', brand: 'Samsung', desc: 'Latest Android flagship', image: 'https://images.unsplash.com/photo-1610945265064-0e34e5519bbf?auto=format&fit=crop&w=800&q=80' },
    { id: '11FDDB38', name: 'iPhone 15', price: 89999, category: 'ELECTRONICS', brand: 'Apple', desc: 'Apple flagship smartphone', image: 'https://images.unsplash.com/photo-1695048133142-1a20484d2569?auto=format&fit=crop&w=800&q=80' },
    { id: '272240DA', name: 'Levi\'s Jeans 511', price: 3499, category: 'CLOTHING', brand: 'Levi\'s', desc: 'Slim fit stretchable denim', image: 'https://images.unsplash.com/photo-1542272604-787c3835535d?auto=format&fit=crop&w=800&q=80' },
    { id: '4EB3143E', name: 'Nike Air Max 270', price: 8999, category: 'SPORTS', brand: 'Nike', desc: 'Comfortable running shoes', image: 'https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=800&q=80' },
    { id: '06B6E7E9', name: 'The Alchemist', price: 399, category: 'BOOKS', brand: 'HarperCollins', desc: 'Best-selling novel by Coelho', image: 'https://images.unsplash.com/photo-1544947950-fa07a98d237f?auto=format&fit=crop&w=800&q=80' },
    { id: '98829BDC', name: 'Sony WH-1000XM5', price: 29999, category: 'ELECTRONICS', brand: 'Sony', desc: 'Noise cancelling headphones', image: 'https://images.unsplash.com/photo-1505740420928-5e560c06d30e?auto=format&fit=crop&w=800&q=80' },
    { id: '7A22D81A', name: 'Instant Pot Duo 7', price: 6999, category: 'HOME_APPLIANCES', brand: 'Instant Pot', desc: '7-in-1 Pressure Cooker', image: 'https://images.unsplash.com/photo-1584269600464-37b1b58a9fe7?auto=format&fit=crop&w=800&q=80' },
    { id: '5F9D5205', name: 'Lakme Face Serum', price: 1299, category: 'BEAUTY', brand: 'Lakme', desc: 'Vitamin C brightening serum', image: 'https://images.unsplash.com/photo-1620916566398-39f1143f7c0e?auto=format&fit=crop&w=800&q=80' }
];

let cart = [];
let orders = JSON.parse(localStorage.getItem('orders')) || [];

// Navigation Logic
function showPage(pageId) {
    // Hide all pages
    document.querySelectorAll('.page-section').forEach(p => p.classList.remove('active'));
    // Show target page
    document.getElementById(`${pageId}-page`).classList.add('active');
    
    // Update Sidebar Active State
    document.querySelectorAll('nav li').forEach(li => {
        const text = li.querySelector('span').innerText.toLowerCase();
        if (text.includes(pageId)) {
            li.classList.add('active');
        } else {
            li.classList.remove('active');
        }
    });

    if (pageId === 'catalog') renderProducts(products, 'catalog-grid');
    if (pageId === 'orders') renderOrders();
    
    window.scrollTo(0, 0);
}

// DOM Elements
const productGrid = document.getElementById('product-grid');
const catalogGrid = document.getElementById('catalog-grid');
const ordersList = document.getElementById('orders-list');
const cartPanel = document.getElementById('cart-panel');
const cartItemsContainer = document.getElementById('cart-items');
const cartCount = document.getElementById('cart-count');
const cartTotal = document.getElementById('cart-total');

function logout() {
    if (confirm('Are you sure you want to sign out?')) {
        localStorage.removeItem('theme');
        localStorage.removeItem('orders');
        location.reload();
    }
}

// Render Products
function renderProducts(items, targetId = 'product-grid') {
    const grid = document.getElementById(targetId);
    if (!grid) return;
    
    grid.innerHTML = items.map(p => `
        <div class="product-card">
            <div class="product-image">
                <img src="${p.image}" alt="${p.name}" loading="lazy">
            </div>
            <div class="product-info">
                <span class="category-tag">${p.category}</span>
                <h3>${p.name}</h3>
                <p>${p.desc}</p>
                <div class="price-row">
                    <span class="price">₹${p.price.toLocaleString()}</span>
                    <button class="add-btn" onclick="addToCart('${p.id}')">Add to Cart</button>
                </div>
            </div>
        </div>
    `).join('');
    lucide.createIcons();
}

// Search Logic
function handleSearch(query) {
    const filtered = products.filter(p => 
        p.name.toLowerCase().includes(query.toLowerCase()) || 
        p.brand.toLowerCase().includes(query.toLowerCase())
    );
    renderProducts(filtered);
}

// Cart Logic
function toggleCart() {
    cartPanel.classList.toggle('open');
}

function addToCart(productId) {
    const product = products.find(p => p.id === productId);
    const existing = cart.find(item => item.id === productId);

    if (existing) {
        existing.quantity += 1;
    } else {
        cart.push({ ...product, quantity: 1 });
    }

    updateCartUI();
    showToast(`Added ${product.name} to cart!`);
}

function updateCartUI() {
    cartCount.innerText = cart.reduce((sum, item) => sum + item.quantity, 0);
    
    cartItemsContainer.innerHTML = cart.map(item => `
        <div class="cart-item">
            <div style="background:var(--bg-dark); padding:0.5rem; border-radius:8px;">
                <i data-lucide="${item.icon}" style="width:20px;"></i>
            </div>
            <div class="cart-item-info">
                <h4>${item.name}</h4>
                <p>₹${item.price.toLocaleString()} x ${item.quantity}</p>
            </div>
            <div style="display:flex; gap:0.5rem;">
                <button onclick="changeQty('${item.id}', -1)" style="background:none; border:1px solid var(--border); color:white; border-radius:4px; width:24px; cursor:pointer;">-</button>
                <button onclick="changeQty('${item.id}', 1)" style="background:none; border:1px solid var(--border); color:white; border-radius:4px; width:24px; cursor:pointer;">+</button>
            </div>
        </div>
    `).join('');

    const total = cart.reduce((sum, item) => sum + (item.price * item.quantity), 0);
    cartTotal.innerText = `₹${total.toLocaleString()}`;
    lucide.createIcons();
}

function changeQty(id, delta) {
    const item = cart.find(i => i.id === id);
    if (item) {
        item.quantity += delta;
        if (item.quantity <= 0) {
            cart = cart.filter(i => i.id !== id);
        }
    }
    updateCartUI();
}

function placeOrder() {
    if (cart.length === 0) return alert('Cart is empty!');
    
    const newOrder = {
        id: 'ORD-' + Math.random().toString(36).substr(2, 9).toUpperCase(),
        date: new Date().toLocaleDateString(),
        total: cart.reduce((sum, item) => sum + (item.price * item.quantity), 0),
        items: cart.length,
        status: 'Confirmed'
    };
    
    orders.unshift(newOrder);
    localStorage.setItem('orders', JSON.stringify(orders));
    
    alert('🎉 Order placed successfully! Check "My Orders" for details.');
    cart = [];
    updateCartUI();
    toggleCart();
    renderOrders();
}

function renderOrders() {
    const list = document.getElementById('orders-list');
    if (!list) return;

    if (orders.length === 0) {
        list.innerHTML = '<p style="color:var(--text-dim)">No orders found. Start shopping to see your history!</p>';
        return;
    }

    list.innerHTML = orders.map(o => `
        <div class="order-card">
            <div class="order-header">
                <div>
                    <h3 style="color:var(--primary)">${o.id}</h3>
                    <p style="color:var(--text-dim); font-size:0.8rem;">Placed on ${o.date}</p>
                </div>
                <span class="status-badge status-confirmed">${o.status}</span>
            </div>
            <div style="display:flex; justify-content:space-between; align-items:center;">
                <p>${o.items} Item(s) ordered</p>
                <h3 style="font-weight:900">₹${o.total.toLocaleString()}</h3>
            </div>
        </div>
    `).join('');
}

// Utility: Toast
function showToast(msg) {
    const toast = document.createElement('div');
    toast.style.cssText = `
        position: fixed;
        bottom: 2rem;
        left: 50%;
        transform: translateX(-50%);
        background: rgba(217, 70, 239, 0.9);
        color: white;
        padding: 1rem 2.5rem;
        border-radius: 20px;
        box-shadow: 0 0 30px rgba(217, 70, 239, 0.4);
        z-index: 2000;
        backdrop-filter: blur(10px);
        font-weight: 800;
        letter-spacing: 0.5px;
        text-transform: uppercase;
        font-size: 0.85rem;
        border: 1px solid rgba(255, 255, 255, 0.2);
        animation: toastIn 0.5s cubic-bezier(0.175, 0.885, 0.32, 1.275) forwards;
    `;
    toast.innerText = msg;
    document.body.appendChild(toast);
    setTimeout(() => {
        toast.style.animation = 'toastOut 0.5s ease forwards';
        setTimeout(() => toast.remove(), 500);
    }, 3000);
}

// Interactive Mouse Effect
document.addEventListener('mousemove', e => {
    for(const card of document.getElementsByClassName("product-card")) {
        const rect = card.getBoundingClientRect(),
              x = e.clientX - rect.left,
              y = e.clientY - rect.top;

        card.style.setProperty("--mouse-x", `${x}px`);
        card.style.setProperty("--mouse-y", `${y}px`);
    }
});

// Add Toast Animations to CSS
const style = document.createElement('style');
style.textContent = `
    @keyframes toastIn {
        from { opacity: 0; transform: translate(-50%, 20px) scale(0.9); }
        to { opacity: 1; transform: translate(-50%, 0) scale(1); }
    }
    @keyframes toastOut {
        from { opacity: 1; transform: translate(-50%, 0) scale(1); }
        to { opacity: 0; transform: translate(-50%, -20px) scale(0.9); }
    }
`;
document.head.appendChild(style);

// Initial Render
renderProducts(products);

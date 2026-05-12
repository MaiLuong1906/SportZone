// ============================================
// SportZone – Main JavaScript
// ============================================

document.addEventListener('DOMContentLoaded', function () {

    // ===== NAVBAR SCROLL EFFECT =====
    const navbar = document.getElementById('mainNavbar');
    if (navbar) {
        window.addEventListener('scroll', () => {
            if (window.scrollY > 50) {
                navbar.style.background = 'rgba(17, 24, 39, 0.98)';
            } else {
                navbar.style.background = 'rgba(17, 24, 39, 0.95)';
            }
        });
    }

    // ===== AUTO DISMISS ALERTS =====
    document.querySelectorAll('.alert:not(.alert-permanent)').forEach(alert => {
        setTimeout(() => {
            const bsAlert = bootstrap.Alert.getOrCreateInstance(alert);
            if (bsAlert) bsAlert.close();
        }, 5000);
    });

    // ===== ACTIVE NAV LINK =====
    const currentPath = window.location.pathname;
    document.querySelectorAll('#mainNavbar .nav-link').forEach(link => {
        if (link.getAttribute('href') && currentPath.startsWith(link.getAttribute('href'))
                && link.getAttribute('href') !== '/') {
            link.classList.add('active');
        }
    });

    // ===== CONFIRM DELETE DIALOGS =====
    document.querySelectorAll('[data-confirm]').forEach(el => {
        el.addEventListener('click', function (e) {
            const msg = this.getAttribute('data-confirm') || 'Bạn có chắc muốn thực hiện hành động này?';
            if (!confirm(msg)) e.preventDefault();
        });
    });

    // ===== FORMAT CURRENCY =====
    document.querySelectorAll('[data-currency]').forEach(el => {
        const value = parseFloat(el.dataset.currency);
        if (!isNaN(value)) {
            el.textContent = new Intl.NumberFormat('vi-VN', {
                style: 'currency', currency: 'VND'
            }).format(value);
        }
    });

    // ===== TOOLTIP INIT =====
    document.querySelectorAll('[data-bs-toggle="tooltip"]').forEach(el => {
        new bootstrap.Tooltip(el);
    });

    // ===== POPOVER INIT =====
    document.querySelectorAll('[data-bs-toggle="popover"]').forEach(el => {
        new bootstrap.Popover(el);
    });

    // ===== IMAGE PREVIEW for file inputs =====
    document.querySelectorAll('input[type="file"][data-preview]').forEach(input => {
        input.addEventListener('change', function () {
            const previewId = this.dataset.preview;
            const preview = document.getElementById(previewId);
            if (preview && this.files && this.files[0]) {
                const reader = new FileReader();
                reader.onload = e => { preview.src = e.target.result; };
                reader.readAsDataURL(this.files[0]);
            }
        });
    });
});

// ===== GLOBAL UTILS =====
const SportZone = {
    formatCurrency(amount) {
        return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount);
    },
    showToast(message, type = 'success') {
        const container = document.getElementById('toastContainer')
            || (() => {
                const el = document.createElement('div');
                el.id = 'toastContainer';
                el.className = 'toast-container position-fixed bottom-0 end-0 p-3';
                el.style.zIndex = '9999';
                document.body.appendChild(el);
                return el;
            })();

        const toast = document.createElement('div');
        toast.className = `toast align-items-center text-bg-${type} border-0`;
        toast.setAttribute('role', 'alert');
        toast.innerHTML = `
            <div class="d-flex">
                <div class="toast-body">${message}</div>
                <button type="button" class="btn-close btn-close-white me-2 m-auto" data-bs-dismiss="toast"></button>
            </div>`;
        container.appendChild(toast);
        const bsToast = new bootstrap.Toast(toast, { delay: 3500 });
        bsToast.show();
        toast.addEventListener('hidden.bs.toast', () => toast.remove());
    }
};

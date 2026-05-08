/**
 * 智慧校园学生管理系统 - 公共JS
 * 提供Toast通知、表单验证、加载状态、确认对话框等交互反馈
 */

// ==================== CSRF Token ====================

/**
 * 获取CSRF Token
 */
function getCsrfToken() {
    const meta = document.querySelector('meta[name="csrf-token"]');
    return meta ? meta.getAttribute('content') : '';
}

// ==================== Toast 通知系统 ====================

/**
 * Toast通知管理器
 */
const Toast = {
    container: null,
    
    /**
     * 初始化Toast容器
     */
    init() {
        if (!this.container) {
            this.container = document.getElementById('toast-container');
            if (!this.container) {
                this.container = document.createElement('div');
                this.container.id = 'toast-container';
                document.body.appendChild(this.container);
            }
        }
    },
    
    /**
     * 显示Toast消息
     * @param {string} message - 消息内容
     * @param {string} type - 类型: success, error, warning, info
     * @param {number} duration - 显示时长(ms)
     */
    show(message, type = 'success', duration = 3000) {
        this.init();
        
        const icons = {
            success: 'check-circle',
            error: 'exclamation-circle',
            warning: 'exclamation-triangle',
            info: 'info-circle'
        };
        
        const toast = document.createElement('div');
        toast.className = `toast toast-${type}`;
        toast.innerHTML = `
            <i class="fas fa-${icons[type] || icons.info}"></i>
            <span>${escapeHtml(message)}</span>
            <button class="toast-close" onclick="this.parentElement.remove()">
                <i class="fas fa-times"></i>
            </button>
        `;
        
        this.container.appendChild(toast);
        
        // 入场动画
        requestAnimationFrame(() => {
            toast.classList.add('show');
        });
        
        // 自动消失
        if (duration > 0) {
            setTimeout(() => this.dismiss(toast), duration);
        }
        
        return toast;
    },
    
    /**
     * 关闭Toast
     */
    dismiss(toast) {
        if (!toast || !toast.parentElement) return;
        toast.classList.remove('show');
        toast.classList.add('hide');
        setTimeout(() => toast.remove(), 300);
    },
    
    // 快捷方法
    success(message, duration) { return this.show(message, 'success', duration); },
    error(message, duration) { return this.show(message, 'error', duration); },
    warning(message, duration) { return this.show(message, 'warning', duration); },
    info(message, duration) { return this.show(message, 'info', duration); }
};

// 兼容旧的showToast函数
function showToast(message, type = 'success') {
    Toast.show(message, type);
}

// ==================== 确认对话框 ====================

/**
 * 现代化确认对话框
 */
const Dialog = {
    /**
     * 显示确认对话框
     * @param {Object} options - 配置选项
     * @returns {Promise<boolean>}
     */
    confirm(options = {}) {
        const {
            title = '确认操作',
            message = '确定要执行此操作吗？',
            confirmText = '确定',
            cancelText = '取消',
            type = 'warning' // warning, danger, info
        } = options;
        
        return new Promise((resolve) => {
            const overlay = document.createElement('div');
            overlay.className = 'dialog-overlay';
            
            const icons = {
                warning: 'exclamation-triangle',
                danger: 'trash-alt',
                info: 'info-circle'
            };
            
            overlay.innerHTML = `
                <div class="dialog-box">
                    <div class="dialog-icon dialog-icon-${type}">
                        <i class="fas fa-${icons[type] || icons.warning}"></i>
                    </div>
                    <h3 class="dialog-title">${escapeHtml(title)}</h3>
                    <p class="dialog-message">${escapeHtml(message)}</p>
                    <div class="dialog-actions">
                        <button class="btn btn-secondary dialog-cancel">${escapeHtml(cancelText)}</button>
                        <button class="btn btn-${type === 'danger' ? 'danger' : 'primary'} dialog-confirm">${escapeHtml(confirmText)}</button>
                    </div>
                </div>
            `;
            
            document.body.appendChild(overlay);
            
            // 动画显示
            requestAnimationFrame(() => overlay.classList.add('show'));
            
            const close = (result) => {
                overlay.classList.remove('show');
                setTimeout(() => overlay.remove(), 200);
                resolve(result);
            };
            
            overlay.querySelector('.dialog-cancel').onclick = () => close(false);
            overlay.querySelector('.dialog-confirm').onclick = () => close(true);
            overlay.onclick = (e) => { if (e.target === overlay) close(false); };
            
            // ESC键关闭
            const escHandler = (e) => {
                if (e.key === 'Escape') {
                    close(false);
                    document.removeEventListener('keydown', escHandler);
                }
            };
            document.addEventListener('keydown', escHandler);
            
            // 聚焦确认按钮
            overlay.querySelector('.dialog-confirm').focus();
        });
    },
    
    /**
     * 删除确认对话框
     */
    confirmDelete(itemName = '此项') {
        return this.confirm({
            title: '确认删除',
            message: `确定要删除${itemName}吗？此操作不可撤销。`,
            confirmText: '删除',
            cancelText: '取消',
            type: 'danger'
        });
    }
};

// 兼容旧的confirmAction函数
function confirmAction(message) {
    return confirm(message);
}

// ==================== 加载状态管理 ====================

/**
 * 加载状态管理器
 */
const Loading = {
    overlay: null,
    
    /**
     * 显示全屏加载
     */
    show(message = '加载中...') {
        this.hide(); // 先移除已有的
        
        this.overlay = document.createElement('div');
        this.overlay.className = 'loading-overlay';
        this.overlay.innerHTML = `
            <div class="loading-spinner">
                <div class="spinner"></div>
                <p>${escapeHtml(message)}</p>
            </div>
        `;
        document.body.appendChild(this.overlay);
        requestAnimationFrame(() => this.overlay.classList.add('show'));
    },
    
    /**
     * 隐藏加载
     */
    hide() {
        if (this.overlay) {
            this.overlay.classList.remove('show');
            setTimeout(() => {
                if (this.overlay) {
                    this.overlay.remove();
                    this.overlay = null;
                }
            }, 200);
        }
    },
    
    /**
     * 按钮加载状态
     */
    button(btn, loading = true) {
        if (!btn) return;
        
        if (loading) {
            btn.disabled = true;
            btn.dataset.originalText = btn.innerHTML;
            btn.innerHTML = '<i class="fas fa-spinner fa-spin"></i> 处理中...';
            btn.classList.add('btn-loading');
        } else {
            btn.disabled = false;
            btn.innerHTML = btn.dataset.originalText || btn.innerHTML;
            btn.classList.remove('btn-loading');
        }
    }
};

// ==================== 表单验证 ====================

/**
 * 表单验证器
 */
const FormValidator = {
    /**
     * 验证规则
     */
    rules: {
        required: (value) => value.trim() !== '' || '此字段为必填项',
        email: (value) => !value || /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value) || '请输入有效的邮箱地址',
        phone: (value) => !value || /^1[3-9]\d{9}$/.test(value) || '请输入有效的手机号码',
        minLength: (min) => (value) => !value || value.length >= min || `最少需要${min}个字符`,
        maxLength: (max) => (value) => !value || value.length <= max || `最多允许${max}个字符`,
        number: (value) => !value || !isNaN(value) || '请输入有效的数字',
        range: (min, max) => (value) => {
            if (!value) return true;
            const num = parseFloat(value);
            return (num >= min && num <= max) || `请输入${min}到${max}之间的数字`;
        },
        pattern: (regex, msg) => (value) => !value || regex.test(value) || msg
    },
    
    /**
     * 验证单个字段
     */
    validateField(input) {
        const value = input.value;
        const rules = input.dataset.validate ? input.dataset.validate.split('|') : [];
        
        // 必填验证
        if (input.required && !value.trim()) {
            return this.showError(input, '此字段为必填项');
        }
        
        // 自定义规则验证
        for (const rule of rules) {
            let result;
            if (rule.includes(':')) {
                const [name, param] = rule.split(':');
                if (name === 'min') result = this.rules.minLength(parseInt(param))(value);
                else if (name === 'max') result = this.rules.maxLength(parseInt(param))(value);
                else if (name === 'range') {
                    const [min, max] = param.split(',').map(Number);
                    result = this.rules.range(min, max)(value);
                }
            } else {
                result = this.rules[rule] ? this.rules[rule](value) : true;
            }
            
            if (result !== true) {
                return this.showError(input, result);
            }
        }
        
        this.clearError(input);
        return true;
    },
    
    /**
     * 显示错误
     */
    showError(input, message) {
        this.clearError(input);
        input.classList.add('input-error');
        
        const error = document.createElement('div');
        error.className = 'field-error';
        error.innerHTML = `<i class="fas fa-exclamation-circle"></i> ${message}`;
        
        input.parentElement.appendChild(error);
        
        // 震动效果
        input.classList.add('shake');
        setTimeout(() => input.classList.remove('shake'), 500);
        
        return false;
    },
    
    /**
     * 清除错误
     */
    clearError(input) {
        input.classList.remove('input-error');
        const error = input.parentElement.querySelector('.field-error');
        if (error) error.remove();
    },
    
    /**
     * 验证整个表单
     */
    validate(form) {
        const inputs = form.querySelectorAll('input, select, textarea');
        let isValid = true;
        let firstError = null;
        
        inputs.forEach(input => {
            if (!this.validateField(input)) {
                isValid = false;
                if (!firstError) firstError = input;
            }
        });
        
        if (firstError) {
            firstError.focus();
        }
        
        return isValid;
    },
    
    /**
     * 初始化表单验证
     */
    init(form) {
        if (!form) return;
        
        // 实时验证
        form.querySelectorAll('input, select, textarea').forEach(input => {
            input.addEventListener('blur', () => this.validateField(input));
            input.addEventListener('input', () => {
                if (input.classList.contains('input-error')) {
                    this.validateField(input);
                }
            });
        });
        
        // 提交验证
        form.addEventListener('submit', (e) => {
            if (!this.validate(form)) {
                e.preventDefault();
                // 不显示Toast提示，因为表单下方已经有错误提示
            }
        });
    }
};

// ==================== 工具函数 ====================

/**
 * XSS防护 - 转义HTML
 */
function escapeHtml(text) {
    if (!text) return '';
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

/**
 * 防抖函数
 */
function debounce(func, wait = 300) {
    let timeout;
    return function executedFunction(...args) {
        const later = () => {
            clearTimeout(timeout);
            func(...args);
        };
        clearTimeout(timeout);
        timeout = setTimeout(later, wait);
    };
}

/**
 * 节流函数
 */
function throttle(func, limit = 300) {
    let inThrottle;
    return function(...args) {
        if (!inThrottle) {
            func.apply(this, args);
            inThrottle = true;
            setTimeout(() => inThrottle = false, limit);
        }
    };
}

/**
 * 格式化日期
 */
function formatDate(dateStr) {
    if (!dateStr) return '-';
    return new Date(dateStr).toLocaleDateString('zh-CN');
}

/**
 * 格式化日期时间
 */
function formatDateTime(dateStr) {
    if (!dateStr) return '-';
    return new Date(dateStr).toLocaleString('zh-CN');
}

// ==================== HTTP 请求 ====================

/**
 * 发送JSON POST请求（带CSRF Token和加载状态）
 */
async function postJson(url, data, options = {}) {
    const { showLoading = false, loadingText = '处理中...' } = options;
    
    try {
        if (showLoading) Loading.show(loadingText);
        
        const response = await fetch(url, {
            method: 'POST',
            headers: { 
                'Content-Type': 'application/json',
                'X-CSRF-TOKEN': getCsrfToken()
            },
            body: JSON.stringify(data)
        });
        
        const result = await response.json();
        
        if (!response.ok) {
            throw new Error(result.message || '请求失败');
        }
        
        return result;
    } catch (error) {
        Toast.error(error.message || '网络请求失败');
        throw error;
    } finally {
        if (showLoading) Loading.hide();
    }
}

/**
 * 发送表单POST请求（带CSRF Token）
 */
async function postForm(url, data, options = {}) {
    const { showLoading = false, loadingText = '处理中...' } = options;
    
    try {
        if (showLoading) Loading.show(loadingText);
        
        const formData = new URLSearchParams();
        formData.append('_csrf', getCsrfToken());
        for (const key in data) {
            formData.append(key, data[key]);
        }
        
        const response = await fetch(url, {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: formData
        });
        
        return await response.json();
    } catch (error) {
        Toast.error('网络请求失败');
        throw error;
    } finally {
        if (showLoading) Loading.hide();
    }
}

// ==================== 页面初始化 ====================

document.addEventListener('DOMContentLoaded', function() {
    // 深色模式初始化
    initTheme();
    
    // 移动端导航初始化
    initMobileNav();
    
    // 返回顶部按钮
    initBackToTop();
    
    // 自动隐藏alert消息
    document.querySelectorAll('.alert').forEach(alert => {
        setTimeout(() => {
            alert.style.opacity = '0';
            alert.style.transform = 'translateY(-10px)';
            setTimeout(() => alert.remove(), 300);
        }, 5000);
    });
    
    // 禁用浏览器默认的表单验证提示
    document.querySelectorAll('form').forEach(form => {
        form.setAttribute('novalidate', 'novalidate');
    });
    
    // 为所有表单添加CSRF Token
    document.querySelectorAll('form[method="post"]').forEach(form => {
        if (!form.querySelector('input[name="_csrf"]')) {
            const csrfInput = document.createElement('input');
            csrfInput.type = 'hidden';
            csrfInput.name = '_csrf';
            csrfInput.value = getCsrfToken();
            form.appendChild(csrfInput);
        }
        
        // 初始化表单验证
        FormValidator.init(form);
    });
    
    // 删除按钮确认
    document.querySelectorAll('[data-confirm-delete]').forEach(btn => {
        btn.addEventListener('click', async (e) => {
            e.preventDefault();
            const itemName = btn.dataset.confirmDelete || '此项';
            const confirmed = await Dialog.confirmDelete(itemName);
            if (confirmed) {
                window.location.href = btn.href || btn.dataset.href;
            }
        });
    });
    
    // 通用确认按钮
    document.querySelectorAll('[data-confirm]').forEach(btn => {
        btn.addEventListener('click', async (e) => {
            e.preventDefault();
            const message = btn.dataset.confirm;
            const confirmed = await Dialog.confirm({ message });
            if (confirmed) {
                if (btn.href) window.location.href = btn.href;
                else if (btn.form) btn.form.submit();
            }
        });
    });
    
    // 按钮点击波纹效果
    document.querySelectorAll('.btn').forEach(btn => {
        btn.addEventListener('click', function(e) {
            const ripple = document.createElement('span');
            ripple.className = 'btn-ripple';
            
            const rect = this.getBoundingClientRect();
            const size = Math.max(rect.width, rect.height);
            ripple.style.width = ripple.style.height = size + 'px';
            ripple.style.left = (e.clientX - rect.left - size / 2) + 'px';
            ripple.style.top = (e.clientY - rect.top - size / 2) + 'px';
            
            this.appendChild(ripple);
            setTimeout(() => ripple.remove(), 600);
        });
    });
    
    // 表格行悬停高亮
    document.querySelectorAll('.data-table tbody tr').forEach(row => {
        row.addEventListener('mouseenter', function() {
            this.style.transform = 'scale(1.005)';
        });
        row.addEventListener('mouseleave', function() {
            this.style.transform = '';
        });
    });
    
    // 输入框焦点动画
    document.querySelectorAll('input, select, textarea').forEach(input => {
        input.addEventListener('focus', function() {
            this.parentElement?.classList.add('input-focused');
        });
        input.addEventListener('blur', function() {
            this.parentElement?.classList.remove('input-focused');
        });
    });
    
    // 数字动画效果
    initCountUpAnimation();
    
    // 滚动动画
    initScrollAnimations();
    
    // 实时表单验证
    initRealtimeValidation();
});

// ==================== 移动端导航 ====================

/**
 * 初始化移动端导航
 */
function initMobileNav() {
    const toggle = document.getElementById('mobileMenuToggle');
    const nav = document.getElementById('mobileNav');
    const overlay = document.getElementById('mobileNavOverlay');
    
    if (!toggle || !nav) return;
    
    // 切换菜单
    toggle.addEventListener('click', function() {
        const isOpen = nav.classList.contains('open');
        
        if (isOpen) {
            closeMobileNav();
        } else {
            openMobileNav();
        }
    });
    
    // 点击遮罩关闭
    if (overlay) {
        overlay.addEventListener('click', closeMobileNav);
    }
    
    // ESC键关闭
    document.addEventListener('keydown', function(e) {
        if (e.key === 'Escape' && nav.classList.contains('open')) {
            closeMobileNav();
        }
    });
    
    // 窗口大小变化时关闭移动端菜单
    window.addEventListener('resize', debounce(function() {
        if (window.innerWidth > 768 && nav.classList.contains('open')) {
            closeMobileNav();
        }
    }, 100));
}

/**
 * 打开移动端导航
 */
function openMobileNav() {
    const toggle = document.getElementById('mobileMenuToggle');
    const nav = document.getElementById('mobileNav');
    const overlay = document.getElementById('mobileNavOverlay');
    
    if (toggle) {
        toggle.classList.add('active');
        toggle.querySelector('i').className = 'fas fa-times';
    }
    if (nav) nav.classList.add('open');
    if (overlay) overlay.classList.add('show');
    
    // 禁止body滚动
    document.body.style.overflow = 'hidden';
}

/**
 * 关闭移动端导航
 */
function closeMobileNav() {
    const toggle = document.getElementById('mobileMenuToggle');
    const nav = document.getElementById('mobileNav');
    const overlay = document.getElementById('mobileNavOverlay');
    
    if (toggle) {
        toggle.classList.remove('active');
        toggle.querySelector('i').className = 'fas fa-bars';
    }
    if (nav) nav.classList.remove('open');
    if (overlay) overlay.classList.remove('show');
    
    // 恢复body滚动
    document.body.style.overflow = '';
}

// ==================== 动画效果 ====================

/**
 * 数字增长动画
 */
function initCountUpAnimation() {
    const statValues = document.querySelectorAll('.stat-value');
    
    statValues.forEach(el => {
        const finalValue = parseInt(el.textContent) || 0;
        if (finalValue === 0) return;
        
        let currentValue = 0;
        const duration = 1000;
        const increment = finalValue / (duration / 16);
        
        const animate = () => {
            currentValue += increment;
            if (currentValue < finalValue) {
                el.textContent = Math.floor(currentValue);
                requestAnimationFrame(animate);
            } else {
                el.textContent = finalValue;
            }
        };
        
        // 使用Intersection Observer延迟启动动画
        const observer = new IntersectionObserver((entries) => {
            entries.forEach(entry => {
                if (entry.isIntersecting) {
                    animate();
                    observer.unobserve(el);
                }
            });
        }, { threshold: 0.5 });
        
        observer.observe(el);
    });
}

/**
 * 滚动动画
 */
function initScrollAnimations() {
    const animatedElements = document.querySelectorAll('.page-card, .stat-card, .chart-card, .quick-card');
    
    const observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.style.opacity = '1';
                entry.target.style.transform = 'translateY(0)';
            }
        });
    }, {
        threshold: 0.1,
        rootMargin: '0px 0px -50px 0px'
    });
    
    animatedElements.forEach(el => {
        el.style.opacity = '0';
        el.style.transform = 'translateY(20px)';
        el.style.transition = 'opacity 0.5s ease, transform 0.5s ease';
        observer.observe(el);
    });
}

/**
 * 平滑滚动到元素
 */
function scrollToElement(selector, offset = 80) {
    const element = document.querySelector(selector);
    if (element) {
        const top = element.getBoundingClientRect().top + window.pageYOffset - offset;
        window.scrollTo({ top, behavior: 'smooth' });
    }
}

/**
 * 返回顶部
 */
function scrollToTop() {
    window.scrollTo({ top: 0, behavior: 'smooth' });
}


// ==================== 深色模式 ====================

/**
 * 初始化主题
 */
function initTheme() {
    const toggle = document.getElementById('themeToggle');
    if (!toggle) return;
    
    // 从localStorage读取主题设置
    const savedTheme = localStorage.getItem('theme');
    const prefersDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
    
    // 设置初始主题
    if (savedTheme) {
        document.documentElement.setAttribute('data-theme', savedTheme);
    } else if (prefersDark) {
        document.documentElement.setAttribute('data-theme', 'dark');
    }
    
    // 切换主题
    toggle.addEventListener('click', function() {
        const currentTheme = document.documentElement.getAttribute('data-theme');
        const newTheme = currentTheme === 'dark' ? 'light' : 'dark';
        
        document.documentElement.setAttribute('data-theme', newTheme);
        localStorage.setItem('theme', newTheme);
        
        // 动画效果
        this.style.transform = 'rotate(360deg)';
        setTimeout(() => {
            this.style.transform = '';
        }, 300);
        
        Toast.info(newTheme === 'dark' ? '已切换到深色模式' : '已切换到浅色模式', 2000);
    });
    
    // 监听系统主题变化
    window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', (e) => {
        if (!localStorage.getItem('theme')) {
            document.documentElement.setAttribute('data-theme', e.matches ? 'dark' : 'light');
        }
    });
}

/**
 * 获取当前主题
 */
function getCurrentTheme() {
    return document.documentElement.getAttribute('data-theme') || 
           (window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light');
}

/**
 * 设置主题
 */
function setTheme(theme) {
    document.documentElement.setAttribute('data-theme', theme);
    localStorage.setItem('theme', theme);
}

// ==================== 返回顶部 ====================

/**
 * 初始化返回顶部按钮
 */
function initBackToTop() {
    // 创建按钮
    const btn = document.createElement('button');
    btn.className = 'back-to-top';
    btn.innerHTML = '<i class="fas fa-arrow-up"></i>';
    btn.setAttribute('aria-label', '返回顶部');
    btn.setAttribute('title', '返回顶部');
    document.body.appendChild(btn);
    
    // 滚动监听
    const toggleVisibility = throttle(() => {
        if (window.scrollY > 300) {
            btn.classList.add('show');
        } else {
            btn.classList.remove('show');
        }
    }, 100);
    
    window.addEventListener('scroll', toggleVisibility);
    
    // 点击事件
    btn.addEventListener('click', () => {
        window.scrollTo({
            top: 0,
            behavior: 'smooth'
        });
    });
}

// ==================== 实时表单验证 ====================

/**
 * 初始化实时表单验证
 */
function initRealtimeValidation() {
    // 邮箱验证
    document.querySelectorAll('input[type="email"]').forEach(input => {
        input.addEventListener('input', debounce(function() {
            validateEmail(this);
        }, 300));
    });
    
    // 手机号验证
    document.querySelectorAll('input[name="phone"], input[data-validate*="phone"]').forEach(input => {
        input.addEventListener('input', debounce(function() {
            validatePhone(this);
        }, 300));
    });
    
    // 密码强度检测
    document.querySelectorAll('input[type="password"][name="password"]').forEach(input => {
        // 创建强度指示器
        const strengthContainer = document.createElement('div');
        strengthContainer.className = 'password-strength';
        strengthContainer.innerHTML = `
            <div class="password-strength-bar"></div>
            <div class="password-strength-bar"></div>
            <div class="password-strength-bar"></div>
        `;
        
        const strengthText = document.createElement('div');
        strengthText.className = 'password-strength-text';
        
        input.parentElement.appendChild(strengthContainer);
        input.parentElement.appendChild(strengthText);
        
        input.addEventListener('input', function() {
            const strength = checkPasswordStrength(this.value);
            strengthContainer.className = 'password-strength ' + strength.level;
            strengthText.textContent = strength.text;
        });
    });
    
    // 必填字段验证
    document.querySelectorAll('input[required], select[required], textarea[required]').forEach(input => {
        input.addEventListener('blur', function() {
            if (!this.value.trim()) {
                showFieldError(this, '此字段为必填项');
            } else {
                clearFieldError(this);
            }
        });
    });
    
    // 数字范围验证
    document.querySelectorAll('input[type="number"]').forEach(input => {
        input.addEventListener('input', function() {
            const min = parseFloat(this.min);
            const max = parseFloat(this.max);
            const value = parseFloat(this.value);
            
            if (!isNaN(min) && value < min) {
                showFieldError(this, `最小值为 ${min}`);
            } else if (!isNaN(max) && value > max) {
                showFieldError(this, `最大值为 ${max}`);
            } else {
                clearFieldError(this);
            }
        });
    });
}

/**
 * 验证邮箱
 */
function validateEmail(input) {
    const value = input.value.trim();
    if (!value) {
        clearFieldError(input);
        return true;
    }
    
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (!emailRegex.test(value)) {
        showFieldError(input, '请输入有效的邮箱地址');
        return false;
    }
    
    clearFieldError(input);
    showFieldSuccess(input);
    return true;
}

/**
 * 验证手机号
 */
function validatePhone(input) {
    const value = input.value.trim();
    if (!value) {
        clearFieldError(input);
        return true;
    }
    
    const phoneRegex = /^1[3-9]\d{9}$/;
    if (!phoneRegex.test(value)) {
        showFieldError(input, '请输入有效的手机号码');
        return false;
    }
    
    clearFieldError(input);
    showFieldSuccess(input);
    return true;
}

/**
 * 检查密码强度
 */
function checkPasswordStrength(password) {
    if (!password) {
        return { level: '', text: '' };
    }
    
    let score = 0;
    
    // 长度检查
    if (password.length >= 6) score++;
    if (password.length >= 8) score++;
    if (password.length >= 12) score++;
    
    // 复杂度检查
    if (/[a-z]/.test(password)) score++;
    if (/[A-Z]/.test(password)) score++;
    if (/[0-9]/.test(password)) score++;
    if (/[^a-zA-Z0-9]/.test(password)) score++;
    
    if (score <= 2) {
        return { level: 'weak', text: '密码强度：弱' };
    } else if (score <= 4) {
        return { level: 'medium', text: '密码强度：中' };
    } else {
        return { level: 'strong', text: '密码强度：强' };
    }
}

/**
 * 显示字段错误
 */
function showFieldError(input, message) {
    clearFieldError(input);
    input.classList.add('input-error');
    
    const error = document.createElement('div');
    error.className = 'field-error';
    error.innerHTML = `<i class="fas fa-exclamation-circle"></i> ${message}`;
    
    input.parentElement.appendChild(error);
}

/**
 * 显示字段成功
 */
function showFieldSuccess(input) {
    input.classList.remove('input-error');
    input.classList.add('input-success');
    
    // 添加成功图标
    const parent = input.parentElement;
    if (!parent.querySelector('.field-success-icon')) {
        const icon = document.createElement('span');
        icon.className = 'field-success-icon';
        icon.innerHTML = '<i class="fas fa-check-circle" style="color: var(--success);"></i>';
        icon.style.cssText = 'position: absolute; right: 12px; top: 50%; transform: translateY(-50%);';
        parent.style.position = 'relative';
        parent.appendChild(icon);
    }
}

/**
 * 清除字段错误
 */
function clearFieldError(input) {
    input.classList.remove('input-error', 'input-success');
    
    const parent = input.parentElement;
    const error = parent.querySelector('.field-error');
    const successIcon = parent.querySelector('.field-success-icon');
    
    if (error) error.remove();
    if (successIcon) successIcon.remove();
}

// ==================== 触摸设备检测 ====================

/**
 * 检测是否为触摸设备
 */
function isTouchDevice() {
    return 'ontouchstart' in window || navigator.maxTouchPoints > 0;
}

/**
 * 检测是否为移动设备
 */
function isMobileDevice() {
    return window.innerWidth <= 768;
}

// 添加设备类型到body
if (isTouchDevice()) {
    document.body.classList.add('touch-device');
}

if (isMobileDevice()) {
    document.body.classList.add('mobile-device');
}

// 窗口大小变化时更新
window.addEventListener('resize', debounce(() => {
    if (isMobileDevice()) {
        document.body.classList.add('mobile-device');
    } else {
        document.body.classList.remove('mobile-device');
    }
}, 200));


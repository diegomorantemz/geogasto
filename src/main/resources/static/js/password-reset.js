// Recuperación de contraseña: solicitud y nueva contraseña.
document.addEventListener('DOMContentLoaded', () => {
    const forgotForm = document.getElementById('forgotForm');
    const resetForm = document.getElementById('resetForm');

    if (forgotForm) {
        initForgotPassword(forgotForm);
    }
    if (resetForm) {
        initResetPassword(resetForm);
    }
});

function initForgotPassword(form) {
    const button = document.getElementById('forgotBtn');

    form.addEventListener('submit', async (event) => {
        event.preventDefault();
        const email = form.elements.namedItem('email');
        const message = validateEmail(email);
        if (!applyValidation(email, message)) {
            email.focus();
            return;
        }

        setAuthButtonLoading(button, true, 'Enviando...');
        try {
            await api.post('/auth/forgot-password', { email: email.value.trim() });
            showSuccess('Si el email está registrado, te enviamos un enlace. Revisa tu correo y la carpeta de spam.');
            form.reset();
        } catch (err) {
            showError(err.message || 'No se pudo enviar el enlace. Intenta de nuevo.');
        } finally {
            setAuthButtonLoading(button, false);
        }
    });
}

function initResetPassword(form) {
    const token = new URLSearchParams(window.location.search).get('token');
    const button = document.getElementById('resetBtn');
    const password = form.elements.namedItem('password');
    const confirmPassword = form.elements.namedItem('confirmPassword');

    if (!token) {
        showError('El enlace no es válido o ya expiró. Solicita uno nuevo.');
        password.disabled = true;
        confirmPassword.disabled = true;
        button.disabled = true;
        return;
    }

    form.addEventListener('submit', async (event) => {
        event.preventDefault();

        const passwordMessage = validateNewPassword(password);
        const confirmMessage = validateConfirmPassword(confirmPassword, password);

        const passwordValid = applyValidation(password, passwordMessage);
        const confirmValid = applyValidation(confirmPassword, confirmMessage);
        if (!passwordValid || !confirmValid) {
            (passwordValid ? confirmPassword : password).focus();
            return;
        }

        setAuthButtonLoading(button, true, 'Guardando...');
        try {
            await api.post('/auth/reset-password', {
                token,
                newPassword: password.value
            });
            showSuccess('Contraseña actualizada. Te llevamos al inicio de sesión...');
            form.reset();
            window.setTimeout(() => {
                window.location.href = '/login.html';
            }, 1600);
        } catch (err) {
            showError(err.message || 'El enlace no es válido o ya expiró.');
            setAuthButtonLoading(button, false);
        }
    });
}

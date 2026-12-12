
document.addEventListener("DOMContentLoaded", function () {

    const registerForm = document.getElementById("registerForm");

    const fullName = document.getElementById("fullName");
    const email = document.getElementById("email");
    const phone = document.getElementById("phone");
    const password = document.getElementById("password");
    const confirmPassword = document.getElementById("confirmPassword");

    const nameError = document.getElementById("nameError");
    const emailError = document.getElementById("emailError");
    const phoneError = document.getElementById("phoneError");
    const passwordError = document.getElementById("passwordError");
    const confirmPasswordError =
        document.getElementById("confirmPasswordError");

    function showError(input, errorElement, message) {
        input.classList.add("invalid");
        errorElement.textContent = message;
    }

    function clearError(input, errorElement) {
        input.classList.remove("invalid");
        errorElement.textContent = "";
    }

    function validateForm() {

        let isValid = true;

        const nameValue = fullName.value.trim();
        const emailValue = email.value.trim();
        const phoneValue = phone.value.trim();
        const passwordValue = password.value;
        const confirmPasswordValue = confirmPassword.value;

        // Full name validation
        clearError(fullName, nameError);

        if (nameValue.length < 3) {
            showError(
                fullName,
                nameError,
                "Name must contain at least 3 characters."
            );
            isValid = false;
        }

        // Email validation
        clearError(email, emailError);

        const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

        if (!emailPattern.test(emailValue)) {
            showError(
                email,
                emailError,
                "Please enter a valid email address."
            );
            isValid = false;
        }

        // Phone validation
        clearError(phone, phoneError);

        const phoneDigits = phoneValue.replace(/\D/g, "");

        if (phoneDigits.length < 10 || phoneDigits.length > 15) {
            showError(
                phone,
                phoneError,
                "Enter a valid phone number."
            );
            isValid = false;
        }

        // Password validation
        clearError(password, passwordError);

        const passwordPattern =
            /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d).{8,72}$/;

        if (!passwordPattern.test(passwordValue)) {
            showError(
                password,
                passwordError,
                "Use at least 8 characters with uppercase, lowercase and a number."
            );
            isValid = false;
        }

        // Confirm password validation
        clearError(confirmPassword, confirmPasswordError);

        if (confirmPasswordValue !== passwordValue) {
            showError(
                confirmPassword,
                confirmPasswordError,
                "Passwords do not match."
            );
            isValid = false;
        }

        return isValid;
    }

    registerForm.addEventListener("submit", function (event) {

        if (!validateForm()) {
            event.preventDefault();
            return;
        }

        const submitButton =
            registerForm.querySelector(".register-button");

        submitButton.disabled = true;
        submitButton.textContent = "Creating Account...";

    });

    fullName.addEventListener("input", function () {
        clearError(fullName, nameError);
    });

    email.addEventListener("input", function () {
        clearError(email, emailError);
    });

    phone.addEventListener("input", function () {
        clearError(phone, phoneError);
    });

    password.addEventListener("input", function () {
        clearError(password, passwordError);
        clearError(confirmPassword, confirmPasswordError);
    });

    confirmPassword.addEventListener("input", function () {
        clearError(confirmPassword, confirmPasswordError);
    });

});

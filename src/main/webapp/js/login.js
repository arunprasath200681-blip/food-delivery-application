
document.addEventListener("DOMContentLoaded", function () {

    const loginForm = document.getElementById("loginForm");

    const email = document.getElementById("email");
    const password = document.getElementById("password");

    const emailError = document.getElementById("emailError");
    const passwordError = document.getElementById("passwordError");

    function showError(input, errorElement, message) {
        input.classList.add("invalid");
        errorElement.textContent = message;
    }

    function clearError(input, errorElement) {
        input.classList.remove("invalid");
        errorElement.textContent = "";
    }

    function validateLogin() {

        let isValid = true;

        const emailValue = email.value.trim();
        const passwordValue = password.value;

        clearError(email, emailError);
        clearError(password, passwordError);

        const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

        if (!emailPattern.test(emailValue)) {
            showError(
                email,
                emailError,
                "Please enter a valid email address."
            );

            isValid = false;
        }

        if (passwordValue.trim() === "") {
            showError(
                password,
                passwordError,
                "Please enter your password."
            );

            isValid = false;
        }

        return isValid;
    }

    loginForm.addEventListener("submit", function (event) {

        if (!validateLogin()) {
            event.preventDefault();
            return;
        }

        const submitButton =
            loginForm.querySelector(".login-button");

        submitButton.disabled = true;
        submitButton.textContent = "Logging in...";

    });

    email.addEventListener("input", function () {
        clearError(email, emailError);
    });

    password.addEventListener("input", function () {
        clearError(password, passwordError);
    });

});

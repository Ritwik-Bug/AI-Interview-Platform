// Shared by login.html and signup.html. Detects which form is
// present on the page and wires up the matching validation.
// Submits now go to the real Spring Boot backend.

const BACKEND_URL = "https://ai-interview-platform-p85v.onrender.com";


function showError(inputEl, errorEl, message) {

    errorEl.textContent = message;

    if (message) {
        inputEl.classList.add("has-error");
    } else {
        inputEl.classList.remove("has-error");
    }

}


function isValidEmail(value) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value);
}


// Shows an error message that came from the BACKEND (like
// "email already exists"), as opposed to our own frontend
// field validation. Reuses the same field-error styling,
// attached under the submit button via a form-level element.
function showServerError(form, message) {

    let banner = form.querySelector(".form-server-error");

    if (!banner) {

        banner = document.createElement("p");
        banner.className = "field-error form-server-error";
        form.appendChild(banner);

    }

    banner.textContent = message;

}


function clearServerError(form) {

    const banner = form.querySelector(".form-server-error");

    if (banner) {
        banner.textContent = "";
    }

}


// Shared helper for calling the backend. Disables the submit
// button while the request is in flight so the user can't
// double-submit, and re-enables it afterward either way.
function submitAuthRequest(form, endpoint, body, onSuccess) {

    const submitBtn = form.querySelector('button[type="submit"]');

    submitBtn.disabled = true;

    const originalText = submitBtn.textContent;

    submitBtn.textContent = "Please wait...";

    clearServerError(form);

    fetch(BACKEND_URL + endpoint, {
        method: "POST",
        headers: {
            "Content-Type": "application/json"
        },
        body: JSON.stringify(body)
    })
        .then(function (response) {

            return response.json().then(function (data) {
                return { ok: response.ok, data: data };
            });

        })
        .then(function (result) {

            if (!result.ok) {
                showServerError(
                    form,
                    result.data.error || "Something went wrong."
                );

                return;
            }

            onSuccess(result.data);

        })
        .catch(function (error) {

            showServerError(
                form,
                "Could not reach the server. Is the backend running?"
            );

            console.error("Auth request failed:", error);

        })
        .finally(function () {

            submitBtn.disabled = false;
            submitBtn.textContent = originalText;

        });

}


const loginForm = document.getElementById("loginForm");
const signupForm = document.getElementById("signupForm");


if (loginForm) {

    const email = document.getElementById("email");
    const emailError = document.getElementById("emailError");

    const password = document.getElementById("password");
    const passwordError = document.getElementById("passwordError");

    loginForm.addEventListener("submit", function (event) {

        event.preventDefault();

        let isValid = true;

        if (!isValidEmail(email.value.trim())) {
            showError(email, emailError, "Enter a valid email address.");
            isValid = false;
        } else {
            showError(email, emailError, "");
        }

        if (password.value.length === 0) {
            showError(password, passwordError, "Enter your password.");
            isValid = false;
        } else {
            showError(password, passwordError, "");
        }

        if (!isValid) {
            return;
        }

        submitAuthRequest(
            loginForm,
            "/api/auth/login",
            {
                email: email.value.trim(),
                password: password.value
            },
            function (data) {

                // No real session/token yet (that comes with
                // JWT later) - for now just confirm it worked
                // and send them into the app.
                alert("Welcome back, " + data.name + "!");

                window.location.href = "index.html";

            }
        );

    });

}


if (signupForm) {

    const name = document.getElementById("name");
    const nameError = document.getElementById("nameError");

    const email = document.getElementById("email");
    const emailError = document.getElementById("emailError");

    const password = document.getElementById("password");
    const passwordError = document.getElementById("passwordError");

    const confirmPassword = document.getElementById("confirmPassword");
    const confirmPasswordError = document.getElementById("confirmPasswordError");

    signupForm.addEventListener("submit", function (event) {

        event.preventDefault();

        let isValid = true;

        if (name.value.trim().length === 0) {
            showError(name, nameError, "Enter your name.");
            isValid = false;
        } else {
            showError(name, nameError, "");
        }

        if (!isValidEmail(email.value.trim())) {
            showError(email, emailError, "Enter a valid email address.");
            isValid = false;
        } else {
            showError(email, emailError, "");
        }

        if (password.value.length < 8) {
            showError(password, passwordError, "Use at least 8 characters.");
            isValid = false;
        } else {
            showError(password, passwordError, "");
        }

        if (confirmPassword.value !== password.value || confirmPassword.value === "") {
            showError(confirmPassword, confirmPasswordError, "Passwords don't match.");
            isValid = false;
        } else {
            showError(confirmPassword, confirmPasswordError, "");
        }

        if (!isValid) {
            return;
        }

        submitAuthRequest(
            signupForm,
            "/api/auth/signup",
            {
                name: name.value.trim(),
                email: email.value.trim(),
                password: password.value
            },
            function (data) {

                alert("Account created! Welcome, " + data.name + ".");

                window.location.href = "login.html";

            }
        );

    });

}


const BACKEND_URL = "https://ai-interview-platform-p85v.onrender.com";

const backendStatus = document.getElementById("backendStatus");

fetch(BACKEND_URL + "/api/health")
    .then(function (response) {
        if (!response.ok) {
            throw new Error("Backend responded with status: " + response.status);
        }

        return response.text();
    })
    .then(function (text) {
        backendStatus.classList.remove("is-offline");
        backendStatus.classList.add("is-online");

        backendStatus.innerHTML =
            '<span class="backend-status-dot"></span> Backend connected';
    })
    .catch(function (error) {
        backendStatus.classList.remove("is-online");
        backendStatus.classList.add("is-offline");

        backendStatus.innerHTML =
            '<span class="backend-status-dot"></span> Backend offline';

        console.error("Could not reach backend:", error);
    });

const startInterviewBtn = document.getElementById("startInterviewBtn");
const getStartedBtn = document.getElementById("getStartedBtn");
const loginBtn = document.getElementById("loginBtn");
const learnMoreBtn = document.getElementById("learnMoreBtn");
const ctaBtn = document.getElementById("ctaBtn");

startInterviewBtn.addEventListener("click", function () {
    window.location.href = "setup.html";
});

getStartedBtn.addEventListener("click", function () {
    window.location.href = "signup.html";
});

loginBtn.addEventListener("click", function () {
    window.location.href = "login.html";
});

learnMoreBtn.addEventListener("click", function () {
    document.getElementById("features").scrollIntoView({
        behavior: "smooth"
    });
});

ctaBtn.addEventListener("click", function () {
    window.location.href = "setup.html";
});

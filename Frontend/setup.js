const uploadZone =
    document.getElementById("uploadZone");

const resumeInput =
    document.getElementById("resumeInput");

const uploadTitle =
    document.getElementById("uploadTitle");

const uploadHint =
    document.getElementById("uploadHint");

const countPills =
    document.querySelectorAll("#countGroup .pill");

const summaryEl =
    document.getElementById("setupSummary");

const startBtn =
    document.getElementById("startBtn");

const loginBtn =
    document.getElementById("loginBtn");


const BACKEND_URL = "https://ai-interview-platform-p85v.onrender.com";


const MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5MB


const selection = {
    resumeFile: null,
    count: 10 // default question count
};


// pre-select the default question count pill
document
    .querySelector('#countGroup .pill[data-count="10"]')
    .classList.add("selected");


function formatFileSize(bytes) {

    const kb = bytes / 1024;

    if (kb < 1024) {
        return kb.toFixed(0) + " KB";
    }

    return (kb / 1024).toFixed(1) + " MB";

}


function handleFile(file) {

    if (!file) {
        return;
    }

    const isAllowedType =
        /\.(pdf|doc|docx)$/i.test(file.name);

    if (!isAllowedType) {

        alert("Please upload a PDF or Word document.");

        return;

    }

    if (file.size > MAX_FILE_SIZE_BYTES) {

        alert("File is too large. Max size is 5MB.");

        return;

    }

    selection.resumeFile = file;

    uploadZone.classList.add("has-file");

    uploadTitle.textContent = file.name;

    uploadHint.textContent =
        formatFileSize(file.size) + " \u00b7 click to change";

    updateSummary();

}


// click-to-browse (the hidden input opens via the <label for="...">)

resumeInput.addEventListener("change", function () {

    handleFile(resumeInput.files[0]);

});


// drag and drop

uploadZone.addEventListener("dragover", function (event) {

    event.preventDefault();

    uploadZone.classList.add("drag-over");

});


uploadZone.addEventListener("dragleave", function () {

    uploadZone.classList.remove("drag-over");

});


uploadZone.addEventListener("drop", function (event) {

    event.preventDefault();

    uploadZone.classList.remove("drag-over");

    handleFile(event.dataTransfer.files[0]);

});


// question count pills

countPills.forEach(function (pill) {

    pill.addEventListener("click", function () {

        countPills.forEach(function (node) {
            node.classList.remove("selected");
        });

        pill.classList.add("selected");

        selection.count = Number(pill.dataset.count);

        updateSummary();

    });

});


function updateSummary() {

    const ready = Boolean(selection.resumeFile);

    startBtn.disabled = !ready;

    if (!ready) {

        summaryEl.textContent =
            "Upload your resume to continue.";

        return;

    }

    summaryEl.textContent =
        selection.resumeFile.name +
        " \u00b7 " +
        selection.count +
        " questions";

}


startBtn.addEventListener("click", function () {

    if (startBtn.disabled) {
        return;
    }

    const originalButtonHtml = startBtn.innerHTML;

    startBtn.disabled = true;

    startBtn.textContent = "Uploading resume...";

    summaryEl.classList.remove("is-error");


    const formData = new FormData();

    // "resume" here must match @RequestParam("resume") in
    // ResumeController on the backend.
    formData.append("resume", selection.resumeFile);

    fetch(BACKEND_URL + "/api/resume/upload", {
        method: "POST",
        body: formData
        // No Content-Type header here on purpose - the browser
        // sets the correct multipart boundary automatically
        // when the body is a FormData object.
    })
        .then(function (response) {

            return response.json().then(function (data) {
                return { ok: response.ok, data: data };
            });

        })
        .then(function (result) {

            if (!result.ok) {
                throw new Error(
                    result.data.error || "Could not process the resume."
                );
            }

            startBtn.textContent = "Generating your questions...";

            // Now that we have the resume text, ask the AI to
            // generate real, tailored questions before moving on.
            return fetch(BACKEND_URL + "/api/interview/generate-questions", {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify({
                    resumeText: result.data.extractedText,
                    questionCount: selection.count
                })
            })
                .then(function (response) {

                    return response.json().then(function (data) {
                        return { ok: response.ok, data: data };
                    });

                })
                .then(function (questionResult) {

                    if (!questionResult.ok) {
                        throw new Error(
                            questionResult.data.error ||
                                "Could not generate interview questions."
                        );
                    }

                    sessionStorage.setItem(
                        "interviewSetup",
                        JSON.stringify({
                            resumeName: result.data.fileName,
                            count: selection.count
                        })
                    );

                    sessionStorage.setItem(
                        "interviewQuestions",
                        JSON.stringify(questionResult.data.questions)
                    );

                    window.location.href = "interview.html";

                });

        })
        .catch(function (error) {

            summaryEl.textContent = error.message;

            summaryEl.classList.add("is-error");

            startBtn.disabled = false;

            startBtn.innerHTML = originalButtonHtml;

            console.error("Setup failed:", error);

        });

});


loginBtn.addEventListener("click", function () {

    window.location.href = "login.html";

});

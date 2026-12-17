const quiz = document.querySelector("[data-quiz]");
if (quiz) {
    const panel = quiz.querySelector(".quiz-progress");
    const progress = panel.querySelector("progress");
    const count = panel.querySelector("[data-count]");
    const updateProgress = () => {
        progress.value = quiz.querySelectorAll('input[type="radio"]:checked').length;
        count.textContent = `${progress.value} / ${progress.max} жауап белгіленді`;
    };
    panel.hidden = false;
    quiz.addEventListener("change", updateProgress);
    window.addEventListener("pageshow", updateProgress);
    updateProgress();
}
document.querySelectorAll("form[data-confirm]").forEach((form) => {
    form.addEventListener("submit", (event) => {
        if (!window.confirm(form.dataset.confirm)) {
            event.preventDefault();
        }
    });
});

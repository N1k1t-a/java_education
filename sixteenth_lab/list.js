const buttons = document.querySelectorAll(".toggle");

for (const button of buttons) {
    button.addEventListener("click", () => {
        const list = button.nextElementSibling;
        list.hidden = !list.hidden;
        button.textContent = list.hidden ? "[+]" : "[-]";
        button.setAttribute("aria-expanded", String(!list.hidden));
    });
}

const form = document.getElementById("add-form");


form.addEventListener("submit", (event) => {
    const itemName = form.elements.itemName.value.trim();
    if (itemName.length > 10) {
        event.preventDefault();
        alert("Название должно быть не длиннее 10 символов");
        return;
    }

    const groupNumber = Number(form.elements.groupNumber.value);
    const groupCount = document.querySelectorAll("ol > li").length;

    if (!Number.isInteger(groupNumber) || groupNumber < 0 || groupNumber > groupCount) {
        event.preventDefault();
        alert("Такого списка нет");
    }
});
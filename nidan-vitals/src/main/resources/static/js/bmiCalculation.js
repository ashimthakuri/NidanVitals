document.addEventListener("DOMContentLoaded", function () {

    const heightInput = document.getElementById('height');
    const weightInput = document.getElementById('weight');
    const bmiInput = document.getElementById('bmi');
    const bmiCategory = document.getElementById('bmi-category');

    function calculateBMI() {
        const height = parseFloat(heightInput.value) / 100;
        const weight = parseFloat(weightInput.value);

        if (height > 0 && weight > 0) {
            const bmi = weight / (height * height);
            bmiInput.value = bmi.toFixed(1);

            if (bmi < 18.5) {
                bmiCategory.textContent = "Underweight";
                bmiCategory.style.color = "blue";
            } else if (bmi < 25) {
                bmiCategory.textContent = "Normal";
                bmiCategory.style.color = "green";
            } else if (bmi < 30) {
                bmiCategory.textContent = "Overweight";
                bmiCategory.style.color = "orange";
            } else {
                bmiCategory.textContent = "Obese";
                bmiCategory.style.color = "red";
            }
        } else {
            bmiInput.value = "";
            bmiCategory.textContent = "";
        }
    }

    heightInput.addEventListener('input', calculateBMI);
    weightInput.addEventListener('input', calculateBMI);
});

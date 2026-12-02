const movePrintButton = document.getElementById("move-print-button");
const cancelPrintButton = document.getElementById("cancel-print-button");

movePrintButton.addEventListener("click",()=>{
    fetch("/api/move-print",{
        method: "POST",
        body: JSON.stringify({

        }),
        headers: {
            'Content-Type': 'application/json'
        }
    });
});
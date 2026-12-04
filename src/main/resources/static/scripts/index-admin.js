import { lastClickedPrint, loadCurrentPrint, loadPrintQueues } from "./index.js";

const movePrintButton = document.getElementById("move-print-button");
const cancelPrintButton = document.getElementById("cancel-print-button");

movePrintButton.addEventListener("click",()=>{
    const positionInp = prompt("What position in the queue do you want to place this print in?");
    if (!isNaN(positionInp) && Number(positionInp) > 0) {
        const position = Number(positionInp);
        fetch(`/api/move-print?printId=${lastClickedPrint['printId']}&position=${position-1}`,{
            method: "POST",
        }).then(resp=>{
            if (!resp.ok) alert("This number is outside of the queue length.");
        });
        setTimeout(()=>{
            loadPrintQueues();
            loadCurrentPrint();
        },300);
    }else {
        alert("This is not a number above 0.");
    }
});

cancelPrintButton.addEventListener("click",()=>{
    fetch(`/api/cancel-print?printId=${lastClickedPrint['printId']}`,{
        method: "POST",
    });
    setTimeout(()=>{
        loadPrintQueues();
        loadCurrentPrint();
    },300);
});
const API_URL = "http://localhost:8080/api/research/process";

let summarizeBtn;
let saveBtn;
let notesArea;
let resultDiv;

document.addEventListener("DOMContentLoaded", init);

function init() {

    summarizeBtn = document.getElementById("summarizeBtn");
    saveBtn = document.getElementById("saveNotesBtn");
    notesArea = document.getElementById("notes");
    resultDiv = document.getElementById("result");

    summarizeBtn.addEventListener("click", summarizePage);
    saveBtn.addEventListener("click", saveNotes);

    loadNotes();
}

function loadNotes(){

    chrome.storage.local.get(["researchNotes"], (data)=>{
        if(data.researchNotes){
            notesArea.value = data.researchNotes;
        }
    });

}

function saveNotes(){

    const notes = notesArea.value;

    chrome.storage.local.set({ researchNotes: notes }, ()=>{
        alert("Notes saved");
    });

}

function summarizePage(){

    summarizeBtn.disabled = true;
    summarizeBtn.innerText = "Loading...";

    resultDiv.innerHTML = "Extracting page content...";

    chrome.tabs.query({active:true,currentWindow:true}, (tabs)=>{

        const tab = tabs[0];

        chrome.scripting.executeScript(
        {
            target:{tabId:tab.id},
            func:extractTextFromPage
        },
        (results)=>{

            if(!results || !results[0]){

                showError("Failed to extract page text");
                return;

            }

            const pageText = results[0].result;

            console.log("Extracted text:", pageText);

            sendToAPI(pageText);

        });

    });

}

function extractTextFromPage(){

    let article = document.querySelector("article");

    let text = "";

    if(article){
        text = article.innerText;
    } else {
        text = document.body.innerText;
    }

    text = text.replace(/\s+/g, " ").trim();

    if(text.length > 5000){
        text = text.substring(0,5000);
    }

    return text;

}

function sendToAPI(content){

    resultDiv.innerHTML = "Generating summary...";

    fetch(API_URL,{
        method:"POST",
        headers:{
            "Content-Type":"application/json"
        },
        body:JSON.stringify({
            operation:"explain in hinglish",
            content:content
        })
    })
    .then(res => res.text())
    .then(data => {

        resultDiv.innerHTML = data;

        summarizeBtn.disabled = false;
        summarizeBtn.innerText = "Summarize Page";

    })
    .catch(err=>{

        console.error(err);

        showError("Server error");

    });

}

function showError(msg){

    resultDiv.innerHTML = `<span style="color:red">${msg}</span>`;

    summarizeBtn.disabled = false;
    summarizeBtn.innerText = "Summarize Page";

}
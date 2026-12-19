var stompClient = null;
var MAX_ROWS = 200;

function setStatus(text, isError) {
    $("#connection-status")
        .text(text)
        .toggleClass("text-danger", Boolean(isError))
        .toggleClass("text-muted", !isError);
}

function setConnected(connected) {
    $("#connect").prop("disabled", connected);
    $("#disconnect").prop("disabled", !connected);
    if (connected) {
        $("#conversation").show();
    }
    else {
        $("#conversation").hide();
    }
    $("#greetings").empty();
}

function connect() {
    if (stompClient !== null) {
        return;
    }
    setStatus("Connecting...");
    $("#connect").prop("disabled", true);
    var socket = new SockJS('/ws-client');
    stompClient = Stomp.over(socket);
    stompClient.connect({}, function (frame) {
        setConnected(true);
        setStatus("Connected");
        console.log('Connected: ' + frame);
        stompClient.subscribe('/topic/logs', function (message) {
            showLog(message.body);
        });
    }, function (error) {
        stompClient = null;
        setConnected(false);
        setStatus("Connection failed", true);
        console.error('WebSocket connection error', error);
    });
}

function disconnect() {
    if (stompClient !== null) {
        stompClient.disconnect();
        stompClient = null;
    }
    setConnected(false);
    setStatus("Disconnected");
    console.log("Disconnected");
}

function showLog(body) {
    var payload;
    try {
        payload = JSON.parse(body);
    }
    catch (e) {
        payload = body;
    }
    var text = typeof payload === "string" ? payload : JSON.stringify(payload, null, 2);

    var row = document.createElement("tr");
    var cell = document.createElement("td");
    var pre = document.createElement("pre");
    pre.className = "log-json";
    pre.textContent = text;
    cell.appendChild(pre);
    row.appendChild(cell);

    var tbody = document.getElementById("greetings");
    tbody.appendChild(row);
    while (tbody.rows.length > MAX_ROWS) {
        tbody.deleteRow(0);
    }
}

$(function () {
    setConnected(false);
    setStatus("Disconnected");
    $("form").on('submit', function (e) {
        e.preventDefault();
    });
    $("#connect").click(function () {
        connect();
    });
    $("#disconnect").click(function () {
        disconnect();
    });
});
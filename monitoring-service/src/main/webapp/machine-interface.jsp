
<!DOCTYPE html>
<html lang="it">
<head>
    <meta charset="UTF-8">
    <title>BeanHub - Unit <%= distributorId %></title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    
    <style>
        body { background-color: #1a1a1a; color: white; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; }
        .drink-card {
            cursor: pointer; transition: all 0.3s;
            background: #2c2c2c; border: 1px solid #444; color: white;
        }
        .drink-card:hover:not(.disabled) {
            transform: translateY(-5px); border-color: #0d6efd; background: #333;
        }
        .status-screen {
            background-color: #000; color: #00ff00;
            font-family: 'Courier New', monospace; min-height: 120px;
            display: flex; align-items: center; justify-content: center;
            border-radius: 8px; border: 3px solid #333; margin-bottom: 20px;
            box-shadow: inset 0 0 10px #00ff0033;
        }
        .blink { animation: blinker 1.5s linear infinite; }
        @keyframes blinker { 50% { opacity: 0; } }
        .disabled { opacity: 0.5; cursor: not-allowed; }
    </style>
</head>
<body>

<div class="container py-4">
    <div class="d-flex justify-content-between align-items-center mb-4 border-bottom pb-3">
        <h3 class="m-0"><i class="fa-solid fa-mug-hot me-2"></i>BeanHub <small class="text-muted">Unit #<%= distributorId %></small></h3>
        <div id="connectionStatus" class="badge bg-danger p-2">DISCONNECTED</div>
    </div>

    <div id="waitingScreen" class="text-center py-5">
        <div class="spinner-grow text-primary mb-4" role="status"></div>
        <h2 class="blink text-info">IDENTIFICATION AWAITED...</h2>
        <p class="text-muted">Use the app to connect.</p>
        <div class="mt-4 p-4 bg-dark border border-secondary rounded d-inline-block shadow">
            <small class="d-block text-uppercase text-muted mb-2">ID Terminal</small>
            <span class="h2 fw-bold text-white"><%= distributorId %></span>
        </div>
    </div>

    <div id="activeScreen" class="d-none animate__animated animate__fadeIn">
        
        <div class="row mb-4">
            <div class="col-md-6">
                <div class="p-3 bg-dark rounded border-start border-4 border-success">
                    <h5 class="m-0">User: <span id="userNameDisplay" class="text-success fw-bold">--</span></h5>
                    <small class="text-muted">Active session</small>
                </div>
            </div>
            <div class="col-md-6">
                <div class="p-3 bg-dark rounded border-start border-4 border-primary text-end">
                    <h5 class="m-0">Credit: <span class="text-primary fw-bold">€ <span id="userCreditDisplay">0.00</span></span></h5>
                    <small class="text-muted">Available balance</small>
                </div>
            </div>
        </div>

        <div class="row justify-content-center">
            <div class="col-12">
                <div class="status-screen shadow" id="displayScreen">
                    <h4 class="m-0">READY FOR DISPENSING</h4>
                </div>
                <div class="progress mb-4 d-none" id="progressBarContainer" style="height: 10px;">
                    <div class="progress-bar progress-bar-striped progress-bar-animated bg-success" role="progressbar" style="width: 0%"></div>
                </div>
            </div>
        </div>

        <div class="row row-cols-2 row-cols-md-4 g-3 mt-2">
            <div class="col">
                <div class="card drink-card text-center p-3 h-100" onclick="prepareDrink('Espresso', 0.50, 3000)">
                    <div class="card-body">
                        <i class="fa-solid fa-coffee-bean fa-3x mb-3 text-warning"></i>
                        <h5>Espresso</h5>
                        <span class="badge bg-outline-light border text-white">€ 0.50</span>
                    </div>
                </div>
            </div>
            <div class="col">
                <div class="card drink-card text-center p-3 h-100" onclick="prepareDrink('Cappuccino', 1.20, 5000)">
                    <div class="card-body">
                        <i class="fa-solid fa-cloud fa-3x mb-3 text-info"></i>
                        <h5>Cappuccino</h5>
                        <span class="badge bg-outline-light border text-white">€ 1.20</span>
                    </div>
                </div>
            </div>
            <div class="col">
                <div class="card drink-card text-center p-3 h-100" onclick="prepareDrink('Tè Limone', 0.80, 4000)">
                    <div class="card-body">
                        <i class="fa-solid fa-leaf fa-3x mb-3 text-success"></i>
                        <h5>Tè Lemon</h5>
                        <span class="badge bg-outline-light border text-white">€ 0.80</span>
                    </div>
                </div>
            </div>
            <div class="col">
                <div class="card drink-card text-center p-3 h-100" onclick="prepareDrink('Cioccolata', 1.50, 6000)">
                    <div class="card-body">
                        <i class="fa-solid fa-cookie-bite fa-3x mb-3 text-danger"></i>
                        <h5>Choccolate</h5>
                        <span class="badge bg-outline-light border text-white">€ 1.50</span>
                    </div>
                </div>
            </div>
        </div> 

        <div class="text-center mt-5">
            <button class="btn btn-sm btn-outline-secondary" onclick="disconnect()">Exit the session</button>
        </div>
    </div>
</div>

<script>
    const distributorId = "<%= distributorId %>";
    const API_BASE = "api"; 
    
    
    const SPRING_API_URL = "http://localhost:8081/api/client"; 

    let isConnected = false;
    let isBusy = false;
    let currentUserId = null; 

    
    window.onload = function() {
        sendHeartbeat();
        setInterval(sendHeartbeat, 30000); 
        setInterval(pollMachineStatus, 2000); 
    };

 
    function pollMachineStatus() {
        if(isBusy) return; 

        fetch(`${API_BASE}/machine/${distributorId}/status`)
            .then(res => res.json())
            .then(data => {
                
                if (data.currentUser && data.currentUser !== "") {
                    
                    showActiveUI(data.currentUser, data.currentUserId, data.currentCredit);
                } else {
                    showWaitingUI();
                }
            })
            .catch(() => console.error("Polling error WildFly"));
    }

    function showActiveUI(user, userId, credit) {
        
        currentUserId = userId; 

        if(isConnected) {
           
            document.getElementById('userCreditDisplay').innerText = credit.toFixed(2);
            return;
        }
        
        isConnected = true;
        document.getElementById('waitingScreen').classList.add('d-none');
        document.getElementById('activeScreen').classList.remove('d-none');
        document.getElementById('userNameDisplay').innerText = user;
        document.getElementById('userCreditDisplay').innerText = credit.toFixed(2);
        
        const badge = document.getElementById('connectionStatus');
        badge.className = "badge bg-success p-2";
        badge.innerText = "ONLINE - User connected";
    }

    function showWaitingUI() {
        if(!isConnected) return;
        
        isConnected = false;
        currentUserId = null;
        
        document.getElementById('waitingScreen').classList.remove('d-none');
        document.getElementById('activeScreen').classList.add('d-none');
        
        const badge = document.getElementById('connectionStatus');
        badge.className = "badge bg-danger p-2";
        badge.innerText = "DISCONNECTED";
    }

   
    function prepareDrink(name, price, time) {
        if (isBusy) return;
        if (!currentUserId) {
            alert("Error: No user identified for payment!");
            return;
        }

        
        fetch(SPRING_API_URL + '/purchase', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json'
            },
            body: JSON.stringify({
                userId: currentUserId,
                amount: price
            })
        })
        .then(response => response.json())
        .then(data => {
            if (data.status === "SUCCESS") {
               
                startDrinkAnimation(name, time, data.newBalance);
            } else if (data.status === "NO_CREDIT") {
                alert("Insufficient credit! Reload from the app.");
            } else {
                alert("Error: " + data.message);
            }
        })
        .catch(error => {
            console.error("Purchase error:", error);
            alert("Bank Communication Error (Spring Boot).");
        });
    }

   
    function startDrinkAnimation(name, time, finalBalance) {
        isBusy = true;
        const display = document.getElementById('displayScreen');
        const progressContainer = document.getElementById('progressBarContainer');
        const progressBar = progressContainer.querySelector('.progress-bar');
        
       
        document.getElementById('userCreditDisplay').innerText = finalBalance.toFixed(2);

        display.innerHTML = `<h4 class="text-warning fw-bold">PREPARATION ${name.toUpperCase()}...</h4>`;
        progressContainer.classList.remove('d-none');
        
        let width = 0;
        const step = 100 / (time / 100);
        
        const interval = setInterval(() => {
            width += step;
            progressBar.style.width = width + '%';
            
            if (width >= 100) {
                clearInterval(interval);
                display.innerHTML = `<h4 class="text-white fw-bold">pick up your ${name.toUpperCase()} ☕</h4>`;
                progressContainer.classList.add('d-none');
                
                setTimeout(() => {
                    isBusy = false;
                    display.innerHTML = '<h4 class="m-0">READY FOR DISPENSING</h4>';
                }, 3000);
            }
        }, 100);
    }

    function disconnect() {
        fetch(`${API_BASE}/machine/${distributorId}/disconnect`, { method: 'POST' })
            .then(() => showWaitingUI());
    }


    function sendHeartbeat() {
        fetch(`${API_BASE}/monitoring/heartbeat/${distributorId}`, { method: 'POST' })
            .then(res => console.log("💓"))
            .catch(() => console.warn("Monitoraggio offline"));
    }
</script>
</body>
</html>
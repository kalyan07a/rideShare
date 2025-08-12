// WebSocket connection
const socket = new SockJS('/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({}, function(frame) {
    console.log('Connected: ' + frame);
    
    // Subscribe to personal queue
    stompClient.subscribe('/user/queue/messages', function(message) {
        showMessage(JSON.parse(message.body));
    });
    
    // Subscribe to conversation topic
    stompClient.subscribe(`/topic/conversation/${Math.min(userId, otherUserId)}-${Math.max(userId, otherUserId)}`, 
        function(message) {
            showMessage(JSON.parse(message.body));
        }
    );
});

// Send message
document.getElementById('sendButton').addEventListener('click', function() {
    const messageInput = document.getElementById('messageInput');
    const content = messageInput.value.trim();
    
    if (content) {
        const message = {
            senderId: userId,
            receiverId: otherUserId,
            content: content,
            timestamp: new Date().toISOString()
        };
        
        stompClient.send("/app/chat", {}, JSON.stringify(message));
        messageInput.value = '';
    }
});

// Display message
function showMessage(message) {
    const messagesDiv = document.getElementById('messages');
    const messageDiv = document.createElement('div');
    
    messageDiv.classList.add('message');
    messageDiv.classList.add(message.senderId === userId ? 'sent' : 'received');
    
    messageDiv.innerHTML = `
        <p>${message.content}</p>
        <small>${new Date(message.timestamp).toLocaleString()}</small>
    `;
    
    messagesDiv.appendChild(messageDiv);
    messagesDiv.scrollTop = messagesDiv.scrollHeight;
}

// Handle Enter key
document.getElementById('messageInput').addEventListener('keypress', function(e) {
    if (e.key === 'Enter') {
        document.getElementById('sendButton').click();
    }
});
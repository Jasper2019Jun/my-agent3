document.addEventListener('DOMContentLoaded', function() {
    const userInput = document.getElementById('userInput');
    const sendBtn = document.getElementById('sendBtn');
    const welcomeScreen = document.getElementById('welcomeScreen');
    const chatMessages = document.getElementById('chatMessages');
    const loadingOverlay = document.getElementById('loadingOverlay');
    const exampleBtns = document.querySelectorAll('.example-btn');

    let messageHistory = [];

    function showLoading() {
        loadingOverlay.style.display = 'flex';
        sendBtn.disabled = true;
        userInput.disabled = true;
    }

    function hideLoading() {
        loadingOverlay.style.display = 'none';
        sendBtn.disabled = false;
        userInput.disabled = false;
        userInput.focus();
    }

    function switchToChat() {
        welcomeScreen.style.display = 'none';
        chatMessages.style.display = 'block';
    }

    function addMessage(content, isUser = false) {
        const messageDiv = document.createElement('div');
        messageDiv.className = `message ${isUser ? 'user-message' : 'agent-message'}`;
        
        const avatar = document.createElement('div');
        avatar.className = 'message-avatar';
        avatar.textContent = isUser ? '👤' : '🤖';
        
        const bubble = document.createElement('div');
        bubble.className = 'message-bubble';
        
        if (isUser) {
            bubble.innerHTML = `<p>${escapeHtml(content)}</p>`;
        } else {
            bubble.innerHTML = formatMessage(content);
        }
        
        if (isUser) {
            messageDiv.appendChild(avatar);
            messageDiv.appendChild(bubble);
        } else {
            messageDiv.appendChild(bubble);
            messageDiv.appendChild(avatar);
        }
        
        chatMessages.appendChild(messageDiv);
        
        messageDiv.classList.add('fade-in');
        scrollToBottom();
    }

    function formatMessage(content) {
        if (!content) return '';
        
        let html = '';
        const lines = content.split('\n');
        
        lines.forEach(line => {
            line = line.trim();
            if (line) {
                if (line.startsWith('【') && line.includes('】')) {
                    const match = line.match(/【([^】]+)】[：:]\s*(.*)/);
                    if (match) {
                        const title = match[1];
                        const content = match[2].trim();
                        html += `<div class="message-section">
                            <div class="section-title">${escapeHtml(title)}</div>
                            <div class="section-content">${escapeHtml(content || '')}</div>
                        </div>`;
                    } else {
                        html += `<p>${escapeHtml(line)}</p>`;
                    }
                } else if (line.includes('**')) {
                    line = line.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>');
                    html += `<p>${line}</p>`;
                } else {
                    html += `<p>${escapeHtml(line)}</p>`;
                }
            }
        });
        
        return html;
    }

    function escapeHtml(text) {
        if (!text) return '';
        const div = document.createElement('div');
        div.textContent = text;
        return div.innerHTML;
    }

    function scrollToBottom() {
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    async function sendMessage(message) {
        if (!message || message.trim() === '') {
            return;
        }

        message = message.trim();
        
        switchToChat();
        
        addMessage(message, true);
        userInput.value = '';
        
        messageHistory.push({
            role: 'user',
            content: message
        });

        showLoading();

        try {
            const response = await fetch('/api/agent/chat', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: JSON.stringify({
                    message: message
                })
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            const data = await response.json();
            hideLoading();

            if (data.success) {
                let responseContent = data.message;
                
                addMessage(responseContent, false);
                
                messageHistory.push({
                    role: 'assistant',
                    content: responseContent
                });
            } else {
                addMessage(data.message || '抱歉，处理您的请求时遇到问题。', false);
            }

        } catch (error) {
            console.error('发送消息时发生错误:', error);
            hideLoading();
            addMessage('抱歉，网络请求失败，请检查网络连接后重试。', false);
        }
    }

    sendBtn.addEventListener('click', function() {
        const message = userInput.value.trim();
        sendMessage(message);
    });

    userInput.addEventListener('keypress', function(e) {
        if (e.key === 'Enter' && !e.shiftKey) {
            e.preventDefault();
            const message = userInput.value.trim();
            sendMessage(message);
        }
    });

    exampleBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const question = this.getAttribute('data-question');
            if (question) {
                sendMessage(question);
            }
        });
    });

    userInput.focus();
});

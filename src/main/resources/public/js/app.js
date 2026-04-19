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
                
                if (data.toolResult && data.toolResult.data) {
                    const toolData = data.toolResult.data;
                    if (data.intentType === 'weather_query') {
                        responseContent = formatWeatherResponse(toolData);
                    } else if (data.intentType === 'clothing_recommendation') {
                        responseContent = formatClothingResponse(toolData);
                    }
                }
                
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

    function formatWeatherResponse(data) {
        if (!data) return '无法获取天气信息。';
        
        let html = '<div class="weather-info">';
        html += '<div class="weather-header">';
        html += `<span class="weather-icon">🌤️</span>`;
        html += `<span class="city-name">${escapeHtml(data.city || '未知城市')}`;
        if (data.country) {
            html += `, ${escapeHtml(data.country)}`;
        }
        html += '</span>';
        html += '</div>';
        
        html += '<div class="weather-details">';
        
        if (data.weatherDescription) {
            html += `<div class="detail-item">
                <span class="detail-label">天气状况</span>
                <span class="detail-value">${escapeHtml(data.weatherDescription)}</span>
            </div>`;
        }
        
        if (data.temperature !== undefined) {
            let tempHtml = `<div class="detail-item">
                <span class="detail-label">温度</span>
                <span class="detail-value">${data.temperature.toFixed(1)}°C`;
            if (data.feelsLike !== undefined && Math.abs(data.temperature - data.feelsLike) > 2) {
                tempHtml += `（体感 ${data.feelsLike.toFixed(1)}°C）`;
            }
            tempHtml += '</span></div>';
            html += tempHtml;
        }
        
        if (data.humidity !== undefined) {
            html += `<div class="detail-item">
                <span class="detail-label">湿度</span>
                <span class="detail-value">${data.humidity.toFixed(0)}%</span>
            </div>`;
        }
        
        if (data.windSpeed !== undefined) {
            html += `<div class="detail-item">
                <span class="detail-label">风速</span>
                <span class="detail-value">${data.windSpeed.toFixed(1)} m/s</span>
            </div>`;
        }
        
        if (data.visibility !== undefined && data.visibility > 0) {
            html += `<div class="detail-item">
                <span class="detail-label">能见度</span>
                <span class="detail-value">${data.visibility} m</span>
            </div>`;
        }
        
        if (data.pressure !== undefined && data.pressure > 0) {
            html += `<div class="detail-item">
                <span class="detail-label">气压</span>
                <span class="detail-value">${data.pressure} hPa</span>
            </div>`;
        }
        
        html += '</div>';
        html += '</div>';
        
        return html;
    }

    function formatClothingResponse(data) {
        if (!data) return '无法获取穿衣建议。';
        
        let html = '<div class="clothing-recommendation">';
        
        html += '<div class="recommendation-header">';
        html += '<span class="recommendation-icon">👔</span>';
        html += '<span class="recommendation-title">穿衣建议</span>';
        html += '</div>';
        
        html += '<div class="recommendation-context">';
        html += `<p>📍 <strong>城市</strong>：${escapeHtml(data.city || '未知城市')}`;
        if (data.country) {
            html += `, ${escapeHtml(data.country)}`;
        }
        html += '</p>';
        
        if (data.temperature !== undefined) {
            html += `<p>🌡️ <strong>当前温度</strong>：${data.temperature.toFixed(1)}°C</p>`;
        }
        
        if (data.weatherDescription) {
            html += `<p>🌤️ <strong>天气状况</strong>：${escapeHtml(data.weatherDescription)}</p>`;
        }
        
        if (data.style && data.style !== 'general') {
            const styleNames = {
                'casual': '休闲风格',
                'formal': '正式风格',
                'sport': '运动风格',
                'business': '商务风格'
            };
            html += `<p>👗 <strong>穿搭风格</strong>：${styleNames[data.style] || data.style}</p>`;
        }
        
        if (data.scenario && data.scenario !== 'general') {
            const scenarioNames = {
                'work': '上班',
                'leisure': '休闲',
                'sport': '运动',
                'travel': '旅行'
            };
            html += `<p>📍 <strong>使用场景</strong>：${scenarioNames[data.scenario] || data.scenario}</p>`;
        }
        
        html += '</div>';
        
        if (data.recommendation) {
            html += '<div class="recommendation-content">';
            html += formatRecommendationDetails(data.recommendation);
            html += '</div>';
        }
        
        html += '</div>';
        
        return html;
    }

    function formatRecommendationDetails(text) {
        if (!text) return '';
        
        let html = '';
        const lines = text.split('\n');
        
        lines.forEach(line => {
            line = line.trim();
            if (line) {
                if (line.startsWith('【') && line.includes('】')) {
                    const match = line.match(/【([^】]+)】[：:]\s*(.*)/);
                    if (match) {
                        const title = match[1];
                        const content = match[2].trim();
                        html += `<div class="rec-block">
                            <div class="rec-title">${escapeHtml(title)}</div>
                            <div class="rec-content">${escapeHtml(content || '')}</div>
                        </div>`;
                    } else {
                        html += `<p class="rec-paragraph">${escapeHtml(line)}</p>`;
                    }
                } else {
                    html += `<p class="rec-paragraph">${escapeHtml(line)}</p>`;
                }
            }
        });
        
        return html;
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

    addCustomStyles();
});

function addCustomStyles() {
    const style = document.createElement('style');
    style.textContent = `
        .fade-in {
            animation: fadeIn 0.3s ease-in-out;
        }
        
        @keyframes fadeIn {
            from {
                opacity: 0;
                transform: translateY(10px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        .weather-info {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            border-radius: 16px;
            padding: 20px;
            color: white;
        }
        
        .weather-header {
            display: flex;
            align-items: center;
            margin-bottom: 16px;
        }
        
        .weather-icon {
            font-size: 32px;
            margin-right: 12px;
        }
        
        .city-name {
            font-size: 1.2rem;
            font-weight: 600;
        }
        
        .weather-details {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
            gap: 12px;
        }
        
        .detail-item {
            background: rgba(255, 255, 255, 0.15);
            border-radius: 8px;
            padding: 12px;
        }
        
        .detail-label {
            display: block;
            font-size: 0.85rem;
            opacity: 0.8;
            margin-bottom: 4px;
        }
        
        .detail-value {
            display: block;
            font-size: 1rem;
            font-weight: 600;
        }
        
        .clothing-recommendation {
            background: #f8fafc;
            border-radius: 16px;
            padding: 20px;
            border: 1px solid #e2e8f0;
        }
        
        .recommendation-header {
            display: flex;
            align-items: center;
            margin-bottom: 16px;
        }
        
        .recommendation-icon {
            font-size: 28px;
            margin-right: 10px;
        }
        
        .recommendation-title {
            font-size: 1.1rem;
            font-weight: 600;
            color: #1e293b;
        }
        
        .recommendation-context {
            background: white;
            border-radius: 12px;
            padding: 16px;
            margin-bottom: 16px;
            border: 1px solid #e2e8f0;
        }
        
        .recommendation-context p {
            margin: 8px 0;
            color: #475569;
        }
        
        .recommendation-context p:first-child {
            margin-top: 0;
        }
        
        .recommendation-context p:last-child {
            margin-bottom: 0;
        }
        
        .recommendation-content {
            background: white;
            border-radius: 12px;
            padding: 16px;
            border: 1px solid #e2e8f0;
        }
        
        .rec-block {
            margin-bottom: 16px;
            padding: 12px;
            background: #f1f5f9;
            border-radius: 8px;
        }
        
        .rec-block:last-child {
            margin-bottom: 0;
        }
        
        .rec-title {
            font-weight: 600;
            color: #4f46e5;
            margin-bottom: 8px;
        }
        
        .rec-content {
            color: #374151;
            line-height: 1.6;
        }
        
        .rec-paragraph {
            color: #374151;
            line-height: 1.6;
            margin-bottom: 8px;
        }
        
        .rec-paragraph:last-child {
            margin-bottom: 0;
        }
        
        .message-section {
            margin-bottom: 12px;
        }
        
        .section-title {
            font-weight: 600;
            color: #4f46e5;
            margin-bottom: 4px;
        }
        
        .section-content {
            color: #374151;
            line-height: 1.6;
        }
    `;
    document.head.appendChild(style);
}

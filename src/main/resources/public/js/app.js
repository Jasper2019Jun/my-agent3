document.addEventListener('DOMContentLoaded', function() {
    const cityInput = document.getElementById('cityInput');
    const searchBtn = document.getElementById('searchBtn');
    const btnText = searchBtn.querySelector('.btn-text');
    const btnLoading = searchBtn.querySelector('.btn-loading');
    const loadingSection = document.getElementById('loadingSection');
    const resultSection = document.getElementById('resultSection');
    const errorSection = document.getElementById('errorSection');
    const errorMessage = document.getElementById('errorMessage');
    const retryBtn = document.getElementById('retryBtn');
    const cityBtns = document.querySelectorAll('.city-btn');

    let lastCity = '';

    function hideAllSections() {
        loadingSection.style.display = 'none';
        resultSection.style.display = 'none';
        errorSection.style.display = 'none';
    }

    function showLoading() {
        hideAllSections();
        loadingSection.style.display = 'flex';
        btnText.style.display = 'none';
        btnLoading.style.display = 'inline';
        searchBtn.disabled = true;
    }

    function hideLoading() {
        btnText.style.display = 'inline';
        btnLoading.style.display = 'none';
        searchBtn.disabled = false;
    }

    function showResult(data) {
        hideAllSections();
        resultSection.style.display = 'block';
        resultSection.classList.add('fade-in');

        const weatherData = data.weatherData;

        document.getElementById('cityName').textContent = 
            `${weatherData.city}, ${weatherData.country}`;
        document.getElementById('weatherDesc').textContent = 
            `${weatherData.weatherDescription} (${weatherData.weatherMain})`;
        document.getElementById('temperature').textContent = 
            weatherData.temperature.toFixed(1);
        document.getElementById('feelsLike').textContent = 
            `${weatherData.feelsLike.toFixed(1)}°C`;
        document.getElementById('humidity').textContent = 
            `${weatherData.humidity.toFixed(0)}%`;
        document.getElementById('windSpeed').textContent = 
            `${weatherData.windSpeed.toFixed(1)} m/s`;
        document.getElementById('pressure').textContent = 
            `${weatherData.pressure} hPa`;
        document.getElementById('visibility').textContent = 
            `${weatherData.visibility} m`;

        const recommendationContent = document.getElementById('recommendationContent');
        const formattedRecommendation = formatRecommendation(data.clothingRecommendation);
        recommendationContent.innerHTML = formattedRecommendation;
    }

    function formatRecommendation(text) {
        if (!text) return '';

        text = text.trim();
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
                            <div class="rec-title">${title}</div>
                            <div class="rec-content">${content || ''}</div>
                        </div>`;
                    } else {
                        html += `<p class="rec-paragraph">${line}</p>`;
                    }
                } else {
                    html += `<p class="rec-paragraph">${line}</p>`;
                }
            }
        });

        return html;
    }

    function showError(message) {
        hideAllSections();
        errorSection.style.display = 'block';
        errorSection.classList.add('fade-in');
        errorMessage.textContent = message;
    }

    async function searchWeather(city) {
        if (!city || city.trim() === '') {
            showError('请输入城市名称');
            return;
        }

        city = city.trim();
        lastCity = city;

        showLoading();

        try {
            const response = await fetch(`/api/weather?city=${encodeURIComponent(city)}`, {
                method: 'GET',
                headers: {
                    'Content-Type': 'application/json',
                }
            });

            if (!response.ok) {
                throw new Error(`HTTP error! status: ${response.status}`);
            }

            const data = await response.json();

            if (data.success) {
                showResult(data);
            } else {
                throw new Error(data.message || '查询失败');
            }

        } catch (error) {
            console.error('查询天气时发生错误:', error);
            showError(error.message || '网络请求失败，请检查网络连接后重试');
        } finally {
            hideLoading();
        }
    }

    searchBtn.addEventListener('click', function() {
        const city = cityInput.value.trim();
        searchWeather(city);
    });

    cityInput.addEventListener('keypress', function(e) {
        if (e.key === 'Enter') {
            const city = cityInput.value.trim();
            searchWeather(city);
        }
    });

    cityBtns.forEach(btn => {
        btn.addEventListener('click', function() {
            const city = this.getAttribute('data-city');
            cityInput.value = city;
            searchWeather(city);
        });
    });

    retryBtn.addEventListener('click', function() {
        if (lastCity) {
            searchWeather(lastCity);
        } else {
            hideAllSections();
            cityInput.focus();
        }
    });

    cityInput.focus();

    addCustomStyles();
});

function addCustomStyles() {
    const style = document.createElement('style');
    style.textContent = `
        .rec-block {
            margin-bottom: 20px;
            padding: 16px;
            background: white;
            border-radius: 8px;
            border: 1px solid #e5e7eb;
        }
        
        .rec-title {
            font-weight: 600;
            color: #4f46e5;
            font-size: 1.1rem;
            margin-bottom: 8px;
        }
        
        .rec-content {
            color: #374151;
            line-height: 1.8;
        }
        
        .rec-paragraph {
            color: #374151;
            line-height: 1.8;
            margin-bottom: 12px;
        }
        
        .rec-paragraph:last-child {
            margin-bottom: 0;
        }
    `;
    document.head.appendChild(style);
}

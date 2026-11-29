// Форма планирования экскурсии: при выборе даты и времени оставляем в списке
// только гидов, свободных в это время (запрос к /guides/free).
// Если JavaScript недоступен, форма всё равно работает: занятость проверяет сервер.
(function () {
    'use strict';

    var dateEl = document.getElementById('date');
    var timeEl = document.getElementById('time');
    var guideEl = document.getElementById('guideId');
    var hintEl = document.getElementById('guide-hint');
    var submitEl = document.getElementById('submit-btn');
    if (!dateEl || !timeEl || !guideEl) {
        return;
    }

    var url = guideEl.getAttribute('data-url');
    var excludeId = guideEl.getAttribute('data-exclude');
    var requestNo = 0; // защита от «устаревших» ответов при быстрой смене значений

    function setHint(text, warn) {
        if (!hintEl) { return; }
        hintEl.textContent = text;
        hintEl.classList.toggle('hint-warn', !!warn);
    }

    function rebuildOptions(guides) {
        var selected = guideEl.value;

        while (guideEl.options.length > 0) {
            guideEl.remove(0);
        }
        var placeholder = document.createElement('option');
        placeholder.value = '';
        placeholder.textContent = '— выберите гида —';
        guideEl.appendChild(placeholder);

        guides.forEach(function (g) {
            var option = document.createElement('option');
            option.value = String(g.id);
            option.textContent = g.specialization ? g.fullName + ' — ' + g.specialization : g.fullName;
            guideEl.appendChild(option);
        });

        // оставляем выбор, только если этот гид по-прежнему свободен
        var stillFree = guides.some(function (g) { return String(g.id) === selected; });
        guideEl.value = stillFree ? selected : '';
    }

    function refresh() {
        if (!dateEl.value || !timeEl.value) {
            return;
        }
        var current = ++requestNo;
        var params = new URLSearchParams({ date: dateEl.value, time: timeEl.value });
        if (excludeId) {
            params.set('excludeId', excludeId);
        }

        fetch(url + '?' + params.toString())
            .then(function (response) {
                if (!response.ok) { throw new Error('HTTP ' + response.status); }
                return response.json();
            })
            .then(function (guides) {
                if (current !== requestNo) { return; }
                rebuildOptions(guides);
                if (guides.length === 0) {
                    setHint('На выбранное время нет свободных гидов. Выберите другую дату или время.', true);
                } else {
                    setHint('Показаны только гиды, свободные в выбранное время.', false);
                }
                if (submitEl) { submitEl.disabled = guides.length === 0; }
            })
            .catch(function () {
                if (current !== requestNo) { return; }
                setHint('Не удалось обновить список гидов. Занятость будет проверена при сохранении.', true);
                if (submitEl) { submitEl.disabled = false; }
            });
    }

    dateEl.addEventListener('change', refresh);
    timeEl.addEventListener('change', refresh);
})();

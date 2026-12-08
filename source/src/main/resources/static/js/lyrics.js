document.addEventListener('DOMContentLoaded', () => {
    const box = document.getElementById('lyrics-box');
    const audio = document.getElementById('song-audio');
    if (!box) return;

    const LEAD = 0.25;      // start highlighting this many seconds early
    const GLIDE_MS = 650;   // how long the scroll glide takes

    const raw = box.dataset.lrc || '';
    const re = /^\[(\d+):(\d+(?:\.\d+)?)\]\s*(.*)$/;
    const lines = [];

    raw.split(/\r?\n/).forEach(l => {
        const m = l.trim().match(re);
        if (m) lines.push({ t: parseInt(m[1], 10) * 60 + parseFloat(m[2]), text: m[3] });
    });

    // No timestamps (or no audio): fall back to plain lyrics
    if (lines.length === 0 || !audio) {
        box.textContent = raw;
        box.style.whiteSpace = 'pre-line';
        box.classList.add('text-white-50');
        return;
    }

    lines.sort((a, b) => a.t - b.t);

    const els = lines.map(l => {
        const p = document.createElement('p');
        p.className = 'lrc-line';
        p.textContent = l.text || '♪';
        p.addEventListener('click', () => {
            audio.currentTime = l.t;
            audio.play();
        });
        box.appendChild(p);
        return p;
    });

    let active = -2;
    let scrollRaf = null;
    let tickRaf = null;
    let browseTimer = null;

    // Our own eased scroll (much smoother than the browser's)
    function glideTo(target) {
        cancelAnimationFrame(scrollRaf);
        const start = box.scrollTop;
        const delta = target - start;
        if (Math.abs(delta) < 1) return;
        const t0 = performance.now();
        const ease = t => 1 - Math.pow(1 - t, 4);
        const step = now => {
            const p = Math.min((now - t0) / GLIDE_MS, 1);
            box.scrollTop = start + delta * ease(p);
            if (p < 1) scrollRaf = requestAnimationFrame(step);
        };
        scrollRaf = requestAnimationFrame(step);
    }

    function scrollToActive() {
        if (active < 0) { glideTo(0); return; }
        const el = els[active];
        glideTo(el.offsetTop - box.clientHeight / 2 + el.offsetHeight / 2);
    }

    function render(idx) {
        els.forEach((el, i) => {
            el.dataset.d = Math.min(Math.abs(i - idx), 4);
            el.classList.toggle('active', i === idx);
        });
    }

    function update(time) {
        let idx = -1;
        for (let i = 0; i < lines.length; i++) {
            if (lines[i].t <= time) idx = i; else break;
        }
        if (idx === active) return;
        active = idx;
        render(idx);
        if (!box.classList.contains('browsing')) scrollToActive();
    }

    // Check the song time on every frame
    function tick() {
        update(audio.currentTime + LEAD);
        tickRaf = requestAnimationFrame(tick);
    }

    audio.addEventListener('play', () => {
        cancelAnimationFrame(tickRaf);
        tickRaf = requestAnimationFrame(tick);
    });
    audio.addEventListener('pause', () => cancelAnimationFrame(tickRaf));
    audio.addEventListener('ended', () => cancelAnimationFrame(tickRaf));
    audio.addEventListener('seeked', () => update(audio.currentTime + LEAD));

    // If the user scrolls by hand, pause auto-scroll for a moment
    const startBrowsing = () => {
        cancelAnimationFrame(scrollRaf);
        box.classList.add('browsing');
        clearTimeout(browseTimer);
        browseTimer = setTimeout(() => {
            box.classList.remove('browsing');
            scrollToActive();
        }, 2500);
    };
    box.addEventListener('wheel', startBrowsing, { passive: true });
    box.addEventListener('touchmove', startBrowsing, { passive: true });

    render(-1);
    update(audio.currentTime + LEAD);
    if (!audio.paused) tickRaf = requestAnimationFrame(tick);
});
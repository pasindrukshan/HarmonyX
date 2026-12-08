document.addEventListener('DOMContentLoaded', () => {
    const audio = document.getElementById('song-audio');
    const playBtn = document.getElementById('hx-play');
    if (!audio || !playBtn) return;

    const seek = document.getElementById('hx-seek');
    const vol = document.getElementById('hx-vol');
    const cur = document.getElementById('hx-cur');
    const dur = document.getElementById('hx-dur');
    const iconPlay = document.getElementById('hx-icon-play');
    const iconPause = document.getElementById('hx-icon-pause');
    let dragging = false;

    const fmt = s => {
        if (!isFinite(s)) return '0:00';
        return Math.floor(s / 60) + ':' + String(Math.floor(s % 60)).padStart(2, '0');
    };
    const paint = (el, pct) => el.style.setProperty('--pct', pct + '%');

    const showPlay = () => { iconPlay.style.display = ''; iconPause.style.display = 'none'; };
    const showPause = () => { iconPlay.style.display = 'none'; iconPause.style.display = ''; };

    const updateMeta = () => { dur.textContent = fmt(audio.duration); };
    const updateTime = () => {
        cur.textContent = fmt(audio.currentTime);
        if (dragging || !audio.duration) return;
        const pct = (audio.currentTime / audio.duration) * 100;
        seek.value = pct;
        paint(seek, pct);
    };

    playBtn.addEventListener('click', () => (audio.paused ? audio.play() : audio.pause()));
    audio.addEventListener('play', showPause);
    audio.addEventListener('pause', showPlay);
    audio.addEventListener('ended', showPlay);
    audio.addEventListener('loadedmetadata', updateMeta);
    audio.addEventListener('timeupdate', updateTime);

    seek.addEventListener('pointerdown', () => { dragging = true; });
    seek.addEventListener('pointerup', () => { dragging = false; });
    seek.addEventListener('input', () => {
        if (!audio.duration) return;
        audio.currentTime = (seek.value / 100) * audio.duration;
        cur.textContent = fmt(audio.currentTime);
        paint(seek, seek.value);
    });

    vol.addEventListener('input', () => {
        audio.volume = vol.value;
        paint(vol, vol.value * 100);
    });

    paint(vol, 100);
    if (audio.readyState >= 1) updateMeta();
});
const gallery = document.querySelector('.rooms-gallery');
const prevBtn = document.querySelector('.prev-btn');
const nextBtn = document.querySelector('.next-btn');
const scrollStep = 380;

function updateScrollButtons() {
    const maxScrollLeft = gallery.scrollWidth - gallery.clientWidth;

    if (maxScrollLeft <= 5) {
        prevBtn.style.visibility = 'hidden';
        nextBtn.style.visibility = 'hidden';
        return;
    }

    prevBtn.style.visibility = 'visible';
    nextBtn.style.visibility = 'visible';
    prevBtn.disabled = gallery.scrollLeft <= 5;
    nextBtn.disabled = gallery.scrollLeft >= maxScrollLeft - 5;
}

prevBtn.addEventListener('click', () => {
    gallery.scrollBy({left: -scrollStep, behavior: 'smooth'});
});

nextBtn.addEventListener('click', () => {
    gallery.scrollBy({left: scrollStep, behavior: 'smooth'});
});

gallery.addEventListener('wheel', (e) => {
    if (e.deltaY !== 0) {
        e.preventDefault();
        gallery.scrollBy({
            left: e.deltaY > 0 ? scrollStep : -scrollStep,
            behavior: 'smooth'
        });
    }
}, {passive: false});

gallery.addEventListener('scroll', updateScrollButtons);
window.addEventListener('resize', updateScrollButtons);

new MutationObserver(updateScrollButtons).observe(gallery, {childList: true});

updateScrollButtons();
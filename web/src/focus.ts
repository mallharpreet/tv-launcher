export function moveFocus(direction: 'next' | 'previous'): void {
  const cards = Array.from(document.querySelectorAll<HTMLButtonElement>('.poster-card'));

  if (cards.length === 0) {
    return;
  }

  const active = document.activeElement;
  const currentIndex = cards.findIndex(function isActiveCard(card) {
    return card === active;
  });

  if (direction === 'next') {
    const nextIndex = currentIndex < 0 ? 0 : Math.min(currentIndex + 1, cards.length - 1);
    cards[nextIndex].focus();
    return;
  }

  const previousIndex = currentIndex <= 0 ? 0 : currentIndex - 1;
  cards[previousIndex].focus();
}

export function focusFirstCard(): void {
  const firstCard = document.querySelector<HTMLButtonElement>('.poster-card');

  if (!firstCard) {
    return;
  }

  firstCard.focus();
}

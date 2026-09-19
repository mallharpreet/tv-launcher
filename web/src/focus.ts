export function moveFocus(direction: 'left' | 'right' | 'up' | 'down'): void {
  const focused = document.activeElement as HTMLElement | null;

  if (direction === 'left' || direction === 'right') {
    moveAlongRow(focused, direction);
    return;
  }

  if (focused && focused.classList.contains('chrome-button')) {
    if (direction === 'down') {
      focusFirstCard();
    }
    return;
  }

  moveBetweenRows(focused, direction);
}

function moveAlongRow(focused: HTMLElement | null, direction: 'left' | 'right'): void {
  if (focused && focused.classList.contains('chrome-button')) {
    const buttons = Array.from(document.querySelectorAll<HTMLButtonElement>('.chrome-button'));
    const currentIndex = buttons.findIndex(function isActiveButton(button) {
      return button === focused;
    });
    const delta = direction === 'right' ? 1 : -1;
    const nextIndex = Math.min(Math.max(currentIndex + delta, 0), buttons.length - 1);
    buttons[nextIndex].focus();
    return;
  }

  const row = focused?.closest('.poster-row');
  const cards = row
    ? Array.from(row.querySelectorAll<HTMLButtonElement>('.poster-card'))
    : Array.from(document.querySelectorAll<HTMLButtonElement>('.poster-card'));

  if (cards.length === 0) {
    document.querySelector<HTMLButtonElement>('.chrome-button')?.focus();
    return;
  }

  const currentIndex = cards.findIndex(function isActiveCard(card) {
    return card === focused;
  });
  const delta = direction === 'right' ? 1 : -1;
  const nextIndex = Math.min(Math.max(currentIndex + delta, 0), cards.length - 1);
  cards[nextIndex].focus();
}

function moveBetweenRows(focused: HTMLElement | null, direction: 'up' | 'down'): void {
  const rows = Array.from(document.querySelectorAll<HTMLElement>('.poster-row'));
  const currentRow = focused?.closest('.poster-row');
  const rowIndex = rows.findIndex(function isCurrentRow(row) {
    return row === currentRow;
  });

  if (direction === 'up' && rowIndex <= 0) {
    document.querySelector<HTMLButtonElement>('.chrome-button')?.focus();
    return;
  }

  const nextRowIndex = direction === 'down' ? rowIndex + 1 : rowIndex - 1;

  if (nextRowIndex < 0 || nextRowIndex >= rows.length) {
    return;
  }

  const nextCards = Array.from(rows[nextRowIndex].querySelectorAll<HTMLButtonElement>('.poster-card'));

  if (nextCards.length === 0) {
    return;
  }

  nextCards[0].focus();
}

export function focusFirstCard(): void {
  const firstCard = document.querySelector<HTMLButtonElement>('.poster-card');

  if (firstCard) {
    firstCard.focus();
    return;
  }

  document.querySelector<HTMLButtonElement>('.chrome-button')?.focus();
}

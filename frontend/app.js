const form = document.querySelector('form');
const button = document.querySelector('button');
const output = document.querySelector('#response');

form.addEventListener('submit', async (event) => {
  event.preventDefault();
  button.disabled = true;
  output.textContent = 'Waiting...';
  try {
    const response = await fetch('/proxy', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(Object.fromEntries(new FormData(form))),
    });
    // textContent shows HTML from a target as text instead of running it.
    output.textContent = `HTTP ${response.status}\n\n${await response.text()}`;
  } catch (error) {
    output.textContent = `Request failed: ${error.message}`;
  } finally {
    button.disabled = false;
  }
});

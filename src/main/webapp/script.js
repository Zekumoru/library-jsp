document.addEventListener('DOMContentLoaded', function () {
  document.querySelectorAll('form[data-api-method]').forEach(function (form) {
    form.addEventListener('submit', submitApiForm);
  });
});

async function submitApiForm(event) {
  event.preventDefault();

  const form = event.currentTarget;
  const method = form.dataset.apiMethod;
  const confirmMessage = form.dataset.apiConfirm;

  if (confirmMessage && !confirm(confirmMessage)) return;

  const requestOptions = buildRequestOptions(form, method);

  setFormBusy(form, true);
  clearMessage();

  try {
    const response = await fetch(form.action, requestOptions);
    const payload = await readJson(response);

    if (!response.ok) {
      showMessage(payload.message || 'The request failed', 'error');
      return;
    }

    updateBookHeader(payload.data);

    const redirectUrl = getRedirectUrl(form, payload.data);
    if (redirectUrl) {
      window.location.href = redirectUrl;
      return;
    }

    showMessage(payload.message || 'Saved successfully', 'success');
  } catch (error) {
    showMessage('Could not reach the API', 'error');
  } finally {
    setFormBusy(form, false);
  }
}

function buildRequestOptions(form, method) {
  const options = {
    method: method,
    headers: {}
  };

  if (method !== 'DELETE') {
    options.headers['Content-Type'] = 'application/json';
    options.body = JSON.stringify(formToObject(form));
  }

  return options;
}

function formToObject(form) {
  const data = {};
  new FormData(form).forEach(function (value, key) {
    data[key] = value;
  });
  return data;
}

async function readJson(response) {
  try {
    return await response.json();
  } catch (error) {
    return {};
  }
}

function getRedirectUrl(form, data) {
  if (form.dataset.apiRedirectTemplate && data && data.id) {
    return form.dataset.apiRedirectTemplate.replace('{id}', data.id);
  }

  return form.dataset.apiRedirect || '';
}

function updateBookHeader(book) {
  if (!book) return;

  const title = document.querySelector('.js-book-title');
  const author = document.querySelector('.js-book-author');

  if (title) title.textContent = book.title;
  if (author) author.textContent = book.author;
}

function setFormBusy(form, isBusy) {
  form.querySelectorAll('button, input').forEach(function (element) {
    element.disabled = isBusy;
  });
}

function showMessage(message, type) {
  const area = document.getElementById('message-area');
  if (!area) return;

  area.innerHTML = '';

  const paragraph = document.createElement('p');
  paragraph.className = 'message message--' + type;
  paragraph.textContent = message;
  area.appendChild(paragraph);
}

function clearMessage() {
  const area = document.getElementById('message-area');
  if (area) area.innerHTML = '';
}

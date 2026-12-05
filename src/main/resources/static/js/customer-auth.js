(function () {
  const form = document.getElementById('customer-login-form');
  if (!form) return;
  const errorBox = document.getElementById('customer-auth-error');
  const button = document.getElementById('customer-login-button');
  const showError = (message) => { errorBox.textContent = message; errorBox.hidden = false; };
  form.addEventListener('submit', async (event) => {
    event.preventDefault();
    errorBox.hidden = true;
    button.disabled = true;
    button.textContent = 'Signing in…';
    try {
      const url = form.dataset.supabaseUrl;
      const key = form.dataset.supabaseKey;
      if (!url || !key) throw new Error('Customer login is not configured yet. Please contact the administrator.');
      if (!window.supabase || !window.supabase.createClient) throw new Error('Secure login service did not load. Refresh and try again.');
      const client = window.supabase.createClient(url, key);
      const { data, error } = await client.auth.signInWithPassword({
        email: document.getElementById('customer-email').value.trim(),
        password: document.getElementById('customer-password').value
      });
      if (error) throw error;
      const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
      const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;
      const headers = { 'Content-Type': 'application/json' };
      if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;
      const response = await fetch('/customer/auth/session', {
        method: 'POST', credentials: 'same-origin', headers,
        body: JSON.stringify({ accessToken: data.session.access_token })
      });
      const result = await response.json();
      if (!response.ok) {
        await client.auth.signOut();
        throw new Error(result.error || 'This account is not enabled for the customer portal.');
      }
      window.location.assign(result.redirect || '/customer/dashboard');
    } catch (error) {
      showError(error.message || 'Unable to sign in. Please check your details and try again.');
      button.disabled = false;
      button.textContent = 'Sign in to your projects →';
    }
  });
})();
package com.example.notify.web;

/**
 * The single-page front end, embedded so the app stays a self-contained jar and
 * also works from the plain {@code javac} build (which does not copy resources).
 */
final class WebUi {

    private WebUi() {
    }

    static final String HTML = """
            <!doctype html>
            <html lang="en">
            <head>
            <meta charset="utf-8">
            <meta name="viewport" content="width=device-width, initial-scale=1">
            <title>Notification Dispatcher</title>
            <style>
            :root {
              --bg: #eef2ff;
              --ink: #0f172a;
              --muted: #64748b;
              --line: #e2e8f0;
              --card: #ffffff;
              --accent: #4f46e5;
              --accent-2: #7c3aed;
              --ok: #047857;
              --ok-bg: #d1fae5;
              --bad: #b91c1c;
              --bad-bg: #fee2e2;
            }
            * { box-sizing: border-box; }
            [hidden] { display: none !important; }
            html, body { margin: 0; padding: 0; }
            body {
              min-height: 100vh;
              font-family: ui-sans-serif, system-ui, -apple-system, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
              color: var(--ink);
              background:
                radial-gradient(900px 500px at 10% -10%, #dbeafe 0%, transparent 60%),
                radial-gradient(800px 500px at 100% 0%, #ede9fe 0%, transparent 55%),
                var(--bg);
            }
            .shell { max-width: 1060px; margin: 0 auto; padding: 40px 20px 56px; }
            header { display: flex; align-items: center; gap: 16px; margin-bottom: 28px; }
            .logo { width: 52px; height: 52px; border-radius: 16px; display: grid; place-items: center;
              background: linear-gradient(135deg, var(--accent), var(--accent-2)); color: #fff;
              box-shadow: 0 10px 24px rgba(79,70,229,.35); flex: none; }
            .logo svg { width: 26px; height: 26px; }
            h1 { font-size: 24px; line-height: 1.2; margin: 0 0 4px; letter-spacing: -0.02em; }
            header p { margin: 0; color: var(--muted); font-size: 14px; }
            .layout { display: grid; grid-template-columns: minmax(0, 1.05fr) minmax(0, 1fr); gap: 20px; align-items: start; }
            .card { background: var(--card); border: 1px solid rgba(148,163,184,.28); border-radius: 18px;
              box-shadow: 0 20px 45px -25px rgba(15,23,42,.35); padding: 22px; }
            .card h2 { font-size: 12px; text-transform: uppercase; letter-spacing: .09em; color: var(--muted); margin: 0 0 16px; }
            label { display: block; font-size: 13px; font-weight: 600; margin-bottom: 6px; }
            input[type=text], textarea { width: 100%; border: 1px solid var(--line); border-radius: 10px;
              padding: 10px 12px; font: inherit; font-size: 14px; color: var(--ink); background: #fbfcff;
              transition: border-color .15s, box-shadow .15s; }
            input[type=text]:focus, textarea:focus { outline: none; border-color: var(--accent);
              box-shadow: 0 0 0 3px rgba(79,70,229,.15); }
            textarea { min-height: 92px; resize: vertical; }
            .field { margin-bottom: 14px; }
            .channels { display: grid; gap: 10px; margin: 6px 0 18px; }
            .channel { display: grid; grid-template-columns: auto 74px minmax(0,1fr); align-items: center; gap: 10px;
              padding: 10px; border: 1px solid var(--line); border-radius: 12px; background: #fbfcff;
              transition: opacity .15s, border-color .15s; }
            .channel.off { opacity: .55; }
            .channel input[type=checkbox] { width: 17px; height: 17px; accent-color: var(--accent); cursor: pointer; }
            .badge { font-size: 10px; font-weight: 700; letter-spacing: .08em; text-align: center;
              padding: 5px 7px; border-radius: 999px; }
            .badge.email { color: #1d4ed8; background: #dbeafe; }
            .badge.sms { color: #047857; background: #d1fae5; }
            .badge.push { color: #6d28d9; background: #ede9fe; }
            .channel input[type=text] { padding: 8px 10px; font-size: 13px; }
            .actions { display: flex; gap: 10px; align-items: center; }
            button { font: inherit; font-size: 14px; font-weight: 600; border-radius: 10px; cursor: pointer;
              border: 1px solid transparent; padding: 11px 18px; transition: transform .05s, box-shadow .15s, background .15s; }
            button:active { transform: translateY(1px); }
            button.primary { color: #fff; background: linear-gradient(135deg, var(--accent), var(--accent-2));
              box-shadow: 0 10px 20px -10px rgba(79,70,229,.8); }
            button.primary:disabled { opacity: .65; cursor: wait; }
            button.ghost { background: #fff; color: var(--muted); border-color: var(--line); }
            .hint { color: var(--muted); font-size: 12px; margin: 14px 0 0; }
            .result-card { min-height: 340px; display: flex; flex-direction: column; }
            .empty { flex: 1; display: grid; place-items: center; text-align: center; color: var(--muted);
              padding: 30px 10px; }
            .empty svg { width: 62px; height: 62px; margin-bottom: 14px; opacity: .5; }
            .empty p { margin: 4px 0; font-size: 14px; }
            .summary { display: flex; align-items: center; gap: 10px; padding: 12px 14px; border-radius: 12px;
              font-size: 13px; font-weight: 600; margin-bottom: 14px; }
            .summary.good { background: var(--ok-bg); color: var(--ok); }
            .summary.bad { background: var(--bad-bg); color: var(--bad); }
            .summary .counts { margin-left: auto; font-weight: 600; opacity: .85; }
            .deliveries { display: grid; gap: 8px; }
            .delivery { display: flex; align-items: flex-start; gap: 10px; padding: 11px 12px;
              border: 1px solid var(--line); border-radius: 11px; background: #fbfcff; }
            .delivery .mark { flex: none; width: 22px; height: 22px; border-radius: 999px; display: grid;
              place-items: center; font-size: 11px; font-weight: 800; color: #fff; }
            .delivery.ok .mark { background: #10b981; }
            .delivery.fail .mark { background: #ef4444; }
            .delivery .name { font-weight: 700; font-size: 13px; letter-spacing: .02em; }
            .delivery .detail { color: var(--muted); font-size: 12px; margin-top: 2px; overflow-wrap: anywhere; }
            .error-box { background: var(--bad-bg); color: var(--bad); padding: 12px 14px; border-radius: 11px;
              font-size: 13px; }
            footer { margin-top: 26px; text-align: center; color: var(--muted); font-size: 12px; }
            code { background: rgba(100,116,139,.12); padding: 1px 5px; border-radius: 5px; }
            @media (max-width: 780px) { .layout { grid-template-columns: 1fr; } }
            </style>
            </head>
            <body>
            <div class="shell">
              <header>
                <div class="logo" aria-hidden="true">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 8a6 6 0 0 0-12 0c0 7-3 9-3 9h18s-3-2-3-9"/><path d="M13.7 21a2 2 0 0 1-3.4 0"/></svg>
                </div>
                <div>
                  <h1>Multi-Channel Notification Dispatcher</h1>
                  <p>Send one message to email, SMS and push &mdash; each channel reports its own result.</p>
                </div>
              </header>

              <div class="layout">
                <section class="card">
                  <h2>Compose</h2>
                  <form id="dispatch-form" autocomplete="off">
                    <div class="field">
                      <label for="subject">Subject <span style="color:#94a3b8;font-weight:400">(email only, optional)</span></label>
                      <input type="text" id="subject" name="subject" placeholder="Welcome aboard" value="Welcome aboard">
                    </div>
                    <div class="field">
                      <label for="body">Message</label>
                      <textarea id="body" name="body" required>Thanks for signing up! This is a demo notification from the dispatcher.</textarea>
                    </div>

                    <label>Channels</label>
                    <div class="channels">
                      <div class="channel" data-channel="EMAIL">
                        <input type="checkbox" name="channels" value="EMAIL" id="ch-email" checked>
                        <span class="badge email">EMAIL</span>
                        <input type="text" name="email" id="email" value="alice@example.com" placeholder="alice@example.com">
                      </div>
                      <div class="channel" data-channel="SMS">
                        <input type="checkbox" name="channels" value="SMS" id="ch-sms" checked>
                        <span class="badge sms">SMS</span>
                        <input type="text" name="phone" id="phone" value="+1 (555) 010-2030" placeholder="+1 (555) 010-2030">
                      </div>
                      <div class="channel" data-channel="PUSH">
                        <input type="checkbox" name="channels" value="PUSH" id="ch-push" checked>
                        <span class="badge push">PUSH</span>
                        <input type="text" name="token" id="token" value="device-token-abc123" placeholder="device-token-abc123">
                      </div>
                    </div>

                    <div class="actions">
                      <button class="primary" type="submit" id="send">Dispatch notification</button>
                      <button class="ghost" type="reset">Reset</button>
                    </div>
                    <p class="hint">Delivery is simulated: the server prints each attempt to its console.</p>
                  </form>
                </section>

                <section class="card result-card">
                  <h2>Result</h2>
                  <div class="empty" id="empty">
                    <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M22 2 11 13"/><path d="M22 2 15 22l-4-9-9-4 20-7z"/></svg>
                    <div>
                      <p><strong>No dispatch yet</strong></p>
                      <p>Compose a message and hit <em>Dispatch notification</em>.</p>
                    </div>
                  </div>
                  <div id="output" hidden>
                    <div class="summary" id="summary"></div>
                    <div class="error-box" id="error" hidden></div>
                    <div class="deliveries" id="deliveries"></div>
                  </div>
                </section>
              </div>

              <footer>Try an invalid address such as <code>not-an-email</code> to see failure isolation in action.</footer>
            </div>

            <script>
            (function () {
              'use strict';
              var form = document.getElementById('dispatch-form');
              var rows = Array.prototype.slice.call(document.querySelectorAll('.channel'));
              var send = document.getElementById('send');
              var empty = document.getElementById('empty');
              var output = document.getElementById('output');
              var summary = document.getElementById('summary');
              var errorBox = document.getElementById('error');
              var deliveries = document.getElementById('deliveries');

              function syncChannels() {
                rows.forEach(function (row) {
                  var box = row.querySelector('input[type=checkbox]');
                  var input = row.querySelector('input[type=text]');
                  input.disabled = !box.checked;
                  row.classList.toggle('off', !box.checked);
                });
              }

              rows.forEach(function (row) {
                row.querySelector('input[type=checkbox]').addEventListener('change', syncChannels);
              });
              form.addEventListener('reset', function () { window.setTimeout(syncChannels, 0); });
              syncChannels();

              function clear(node) { while (node.firstChild) { node.removeChild(node.firstChild); } }

              function renderError(message) {
                empty.hidden = true;
                output.hidden = false;
                summary.className = 'summary bad';
                summary.textContent = 'Request rejected';
                errorBox.hidden = false;
                errorBox.textContent = message;
                clear(deliveries);
              }

              function renderResult(data) {
                empty.hidden = true;
                output.hidden = false;
                errorBox.hidden = true;
                summary.className = 'summary ' + (data.ok ? 'good' : 'bad');
                summary.textContent = data.ok ? 'All channels delivered' : 'Delivered with failures';
                var counts = document.createElement('span');
                counts.className = 'counts';
                counts.textContent = data.succeeded + '/' + data.total + ' succeeded';
                summary.appendChild(counts);

                clear(deliveries);
                (data.deliveries || []).forEach(function (item) {
                  var row = document.createElement('div');
                  row.className = 'delivery ' + (item.success ? 'ok' : 'fail');
                  var mark = document.createElement('span');
                  mark.className = 'mark';
                  mark.textContent = item.success ? 'OK' : '!';
                  var text = document.createElement('div');
                  var name = document.createElement('div');
                  name.className = 'name';
                  name.textContent = item.channel;
                  var detail = document.createElement('div');
                  detail.className = 'detail';
                  detail.textContent = item.success ? 'Delivered successfully' : (item.error || 'Delivery failed');
                  text.appendChild(name);
                  text.appendChild(detail);
                  row.appendChild(mark);
                  row.appendChild(text);
                  deliveries.appendChild(row);
                });
              }

              form.addEventListener('submit', function (event) {
                event.preventDefault();
                send.disabled = true;
                send.textContent = 'Dispatching...';
                var payload = new URLSearchParams(new FormData(form));
                fetch('/api/dispatch', {
                  method: 'POST',
                  headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
                  body: payload.toString()
                }).then(function (response) {
                  return response.json();
                }).then(function (data) {
                  if (data.error) {
                    renderError(data.error);
                  } else {
                    renderResult(data);
                  }
                }).catch(function (error) {
                  renderError('Could not reach the server: ' + error.message);
                }).finally(function () {
                  send.disabled = false;
                  send.textContent = 'Dispatch notification';
                });
              });
            })();
            </script>
            </body>
            </html>
            """;
}

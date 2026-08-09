import React, { useEffect, useMemo, useRef, useState } from 'react';
import { createRoot } from 'react-dom/client';
import {
  Bold,
  CheckCircle2,
  FileSpreadsheet,
  FileText,
  Image,
  Italic,
  Loader2,
  Mail,
  Paperclip,
  Send,
  Underline,
  XCircle,
} from 'lucide-react';
import './styles.css';

const API_URL = 'http://localhost:8080/api/email/send-excel';
const DEFAULT_SUBJECT = 'Application for Java Full Stack Developer Opportunities - Shubham Gupta';
const DEFAULT_MESSAGE_HTML = `
  <p>Dear Recruiter,</p>
  <p>
    I hope you are doing well. I am writing to express my interest in suitable
    <strong>Java Backend Developer</strong>, <strong>Spring Boot Developer</strong>,
    or <strong>Full Stack Developer</strong> opportunities within your organization or network.
  </p>
  <p>
    Please find my resume attached for your review. I would be glad to discuss
    how my experience and technical skills can contribute to your team.
  </p>
  <p><strong>Candidate Details</strong></p>
  <table style="border-collapse:collapse;width:100%;max-width:620px;">
    <tbody>
      <tr><td style="padding:6px 0;font-weight:700;width:150px;">First Name</td><td style="padding:6px 0;">Shubham</td></tr>
      <tr><td style="padding:6px 0;font-weight:700;">Last Name</td><td style="padding:6px 0;">Gupta</td></tr>
      <tr><td style="padding:6px 0;font-weight:700;">Skills</td><td style="padding:6px 0;">Java, Spring Boot, Spring MVC, React, MySQL, PostgreSQL, JavaScript, HTML, CSS</td></tr>
      <tr><td style="padding:6px 0;font-weight:700;">Experience</td><td style="padding:6px 0;">2.5 years</td></tr>
      <tr><td style="padding:6px 0;font-weight:700;">Date of Birth</td><td style="padding:6px 0;">11/07/2001</td></tr>
      <tr><td style="padding:6px 0;font-weight:700;">Email</td><td style="padding:6px 0;">shubhamgupta7845@gmail.com</td></tr>
      <tr><td style="padding:6px 0;font-weight:700;">Alternate Email</td><td style="padding:6px 0;">shubh7905456700@gmail.com</td></tr>
      <tr><td style="padding:6px 0;font-weight:700;">Phone</td><td style="padding:6px 0;">7084452413</td></tr>
      <tr><td style="padding:6px 0;font-weight:700;">Location</td><td style="padding:6px 0;">Lucknow, Uttar Pradesh</td></tr>
      <tr><td style="padding:6px 0;font-weight:700;">Notice Period</td><td style="padding:6px 0;">30 days</td></tr>
    </tbody>
  </table>
  <p>
    I would appreciate it if you could consider my profile for any role that
    matches my skills and experience.
  </p>
  <p>
    Thank you for your time and consideration.
  </p>
  <p>
    Regards,<br />
    <strong>Shubham Gupta</strong>
  </p>
`;

function htmlToPlainText(html) {
  const container = document.createElement('div');
  container.innerHTML = html;
  return container.textContent?.trim() || '';
}

function App() {
  const editorRef = useRef(null);
  const [file, setFile] = useState(null);
  const [subject, setSubject] = useState(DEFAULT_SUBJECT);
  const [messageHtml, setMessageHtml] = useState(DEFAULT_MESSAGE_HTML);
  const [images, setImages] = useState([]);
  const [documents, setDocuments] = useState([]);
  const [status, setStatus] = useState({ type: 'idle', text: '' });
  const [result, setResult] = useState(null);
  const [isSending, setIsSending] = useState(false);

  const messageText = useMemo(() => htmlToPlainText(messageHtml), [messageHtml]);
  const attachments = useMemo(() => [...images, ...documents], [images, documents]);
  const canSend = file && subject.trim() && messageText && !isSending;

  useEffect(() => {
    if (editorRef.current && !editorRef.current.innerHTML) {
      editorRef.current.innerHTML = DEFAULT_MESSAGE_HTML;
    }
  }, []);

  function runFormat(command) {
    editorRef.current?.focus();
    document.execCommand(command, false);
    setMessageHtml(editorRef.current?.innerHTML || '');
  }

  function handleEditorInput() {
    setMessageHtml(editorRef.current?.innerHTML || '');
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setResult(null);

    if (!file || !subject.trim() || !messageText) {
      setStatus({ type: 'error', text: 'Please select an Excel file and enter subject and message.' });
      return;
    }

    const formData = new FormData();
    formData.append('file', file);
    formData.append('subject', subject);
    formData.append('message', messageText);
    formData.append('messageHtml', messageHtml);
    attachments.forEach((attachment) => formData.append('attachments', attachment));

    setIsSending(true);
    setStatus({ type: 'loading', text: 'Sending emails...' });

    try {
      const response = await fetch(API_URL, {
        method: 'POST',
        body: formData,
      });
      const data = await response.json();

      if (!response.ok) {
        throw new Error(data.message || 'Unable to send emails.');
      }

      setResult(data);
      setStatus({ type: 'success', text: data.message });
    } catch (error) {
      setStatus({ type: 'error', text: error.message });
    } finally {
      setIsSending(false);
    }
  }

  return (
    <main className="app-shell">
      <section className="workspace">
        <div className="intro">
          <div className="brand-mark">
            <Mail size={28} aria-hidden="true" />
          </div>
          <div>
            <p className="eyebrow">Gmail sender</p>
            <h1>Email Sender</h1>
            <p className="subcopy">Upload an Excel sheet and send a formatted message with attachments.</p>
          </div>
        </div>

        <form className="sender-form" onSubmit={handleSubmit}>
          <label className="upload-zone">
            <input
              type="file"
              accept=".xlsx,.xls"
              onChange={(event) => setFile(event.target.files?.[0] || null)}
            />
            <FileSpreadsheet size={36} aria-hidden="true" />
            <span>{file ? file.name : 'Choose Excel file'}</span>
            <small>.xlsx or .xls</small>
          </label>

          <label className="field">
            <span>Subject</span>
            <input
              type="text"
              value={subject}
              onChange={(event) => setSubject(event.target.value)}
              placeholder="Enter email subject"
            />
          </label>

          <div className="field">
            <span>Message</span>
            <div className="editor-shell">
              <div className="format-toolbar" aria-label="Formatting toolbar">
                <button type="button" title="Bold" onClick={() => runFormat('bold')}>
                  <Bold size={18} aria-hidden="true" />
                </button>
                <button type="button" title="Italic" onClick={() => runFormat('italic')}>
                  <Italic size={18} aria-hidden="true" />
                </button>
                <button type="button" title="Underline" onClick={() => runFormat('underline')}>
                  <Underline size={18} aria-hidden="true" />
                </button>
              </div>
              <div
                ref={editorRef}
                className="message-editor"
                contentEditable
                role="textbox"
                aria-label="Email message"
                data-placeholder="Write the email message"
                onInput={handleEditorInput}
                suppressContentEditableWarning
              />
            </div>
          </div>

          <div className="attachment-grid">
            <label className="attachment-picker">
              <input
                type="file"
                accept="image/*"
                multiple
                onChange={(event) => setImages(Array.from(event.target.files || []))}
              />
              <Image size={22} aria-hidden="true" />
              <span>Images</span>
              <small>{images.length ? `${images.length} selected` : 'Attach images'}</small>
            </label>

            <label className="attachment-picker">
              <input
                type="file"
                accept=".pdf,.doc,.docx,.xls,.xlsx,.ppt,.pptx,.txt"
                multiple
                onChange={(event) => setDocuments(Array.from(event.target.files || []))}
              />
              <FileText size={22} aria-hidden="true" />
              <span>Documents</span>
              <small>{documents.length ? `${documents.length} selected` : 'Attach documents'}</small>
            </label>
          </div>

          {attachments.length > 0 && (
            <div className="attachment-list">
              <Paperclip size={18} aria-hidden="true" />
              <ul>
                {attachments.map((attachment) => (
                  <li key={`${attachment.name}-${attachment.size}`}>{attachment.name}</li>
                ))}
              </ul>
            </div>
          )}

          <button className="send-button" type="submit" disabled={!canSend}>
            {isSending ? <Loader2 className="spin" size={20} aria-hidden="true" /> : <Send size={20} aria-hidden="true" />}
            <span>{isSending ? 'Sending' : 'Send Emails'}</span>
          </button>
        </form>
      </section>

      <aside className="status-panel">
        <div className="panel-header">
          <h2>Status</h2>
          {status.type === 'success' && <CheckCircle2 size={22} aria-hidden="true" />}
          {status.type === 'error' && <XCircle size={22} aria-hidden="true" />}
          {status.type === 'loading' && <Loader2 className="spin" size={22} aria-hidden="true" />}
        </div>
        <p className={`status-text ${status.type}`}>{status.text || 'Waiting for an Excel upload.'}</p>

        {result && (
          <div className="result-grid">
            <div>
              <span>Total found</span>
              <strong>{result.totalFound}</strong>
            </div>
            <div>
              <span>Sent</span>
              <strong>{result.sentCount}</strong>
            </div>
            <div>
              <span>Files</span>
              <strong>{result.attachmentCount}</strong>
            </div>
            <div>
              <span>Failed</span>
              <strong>{result.failedEmails.length}</strong>
            </div>
          </div>
        )}

        {result?.failedEmails?.length > 0 && (
          <div className="failed-list">
            <h3>Failed Emails</h3>
            <ul>
              {result.failedEmails.map((failure) => (
                <li key={failure.email}>
                  <strong>{failure.email}</strong>
                  <span>{failure.reason}</span>
                </li>
              ))}
            </ul>
          </div>
        )}
      </aside>
    </main>
  );
}

createRoot(document.getElementById('root')).render(<App />);

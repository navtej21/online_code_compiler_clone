import { useState, useRef, useEffect } from 'react';
import Editor from '@monaco-editor/react';
import './App.css';

const BACKEND_URL = 'http://localhost:8081';
const WS_URL = 'ws://localhost:8081/ws/job-result';

const DEFAULT_CODE = {
  python: `def fibonacci(n):
    a, b = 0, 1
    for _ in range(n):
        print(a, end=' ')
        a, b = b, a + b

fibonacci(10)`,
  java: `public class Main {
    public static void main(String[] args) {
        int a = 0, b = 1;
        for (int i = 0; i < 10; i++) {
            System.out.print(a + " ");
            int temp = a + b;
            a = b;
            b = temp;
        }
    }
}`
};

function App() {
  const [language, setLanguage] = useState('python');
  const [code, setCode] = useState(DEFAULT_CODE.python);
  const [output, setOutput] = useState({ stdOut: '', stdErr: '', exitCode: null });
  const [status, setStatus] = useState('idle'); // idle | connecting | running | done | error
  const wsRef = useRef(null);
  const pendingJobId = useRef(null);

  useEffect(() => {
    const ws = new WebSocket(WS_URL);

    ws.onopen = () => {
      console.log('WebSocket connected');
    };

    ws.onmessage = (event) => {
      const result = JSON.parse(event.data);
      setOutput(result);
      setStatus('done');
      pendingJobId.current = null;
    };

    ws.onerror = (err) => {
      console.error('WebSocket error', err);
      setStatus('error');
    };

    wsRef.current = ws;

    return () => ws.close();
  }, []);

  const handleLanguageChange = (lang) => {
    setLanguage(lang);
    setCode(DEFAULT_CODE[lang]);
    setOutput({ stdOut: '', stdErr: '', exitCode: null });
    setStatus('idle');
  };

  const handleRun = async () => {
    setStatus('running');
    setOutput({ stdOut: '', stdErr: '', exitCode: null });

    try {
      const response = await fetch(`${BACKEND_URL}/api/execute-async`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ language, code })
      });

      const { jobId } = await response.json();
      pendingJobId.current = jobId;

      if (wsRef.current && wsRef.current.readyState === WebSocket.OPEN) {
        wsRef.current.send(jobId);
      } else {
        setStatus('error');
        setOutput({ stdOut: '', stdErr: 'WebSocket not connected', exitCode: -1 });
      }
    } catch (err) {
      setStatus('error');
      setOutput({ stdOut: '', stdErr: 'Failed to submit job: ' + err.message, exitCode: -1 });
    }
  };

  return (
    <div className="app">
      <header className="topbar">
        <h1>Online GDB</h1>
        <select value={language} onChange={(e) => handleLanguageChange(e.target.value)}>
          <option value="python">Python</option>
          <option value="java">Java</option>
        </select>
        <button onClick={handleRun} disabled={status === 'running'}>
          {status === 'running' ? 'Running...' : 'Run'}
        </button>
      </header>

      <div className="main">
        <div className="editor-pane">
          <Editor
            height="100%"
            language={language}
            theme="vs-dark"
            value={code}
            onChange={(value) => setCode(value)}
            options={{ fontSize: 14, minimap: { enabled: false } }}
          />
        </div>

        <div className="output-pane">
          <div className="output-header">Output</div>
          <div className="output-body">
            {status === 'running' && <div className="status-line">⏳ Running your code...</div>}
            {status === 'idle' && <div className="status-line dim">Click Run to execute</div>}
            {output.stdOut && <pre className="stdout">{output.stdOut}</pre>}
            {output.stdErr && <pre className="stderr">{output.stdErr}</pre>}
            {output.exitCode !== null && (
              <div className={`exit-code ${output.exitCode === 0 ? 'success' : 'failure'}`}>
                Exit code: {output.exitCode}
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

export default App;
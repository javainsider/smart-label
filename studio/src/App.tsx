// SPDX-License-Identifier: Apache-2.0
import { useEffect, useState } from 'react';
import type { LabelTemplate } from './template/types';

interface TemplateSummary {
  id: string;
  name: string;
}

/**
 * Placeholder shell. Planned layout:
 *   left   - toolbox (text, barcode, QR, image, line, box) + template gallery
 *   center - react-konva canvas with rulers in the template unit, grid and snapping
 *   right  - properties panel + field bindings
 *   bottom - sample data editor, live preview from the preview server, Export JSON
 */
export default function App() {
  const [templates, setTemplates] = useState<TemplateSummary[]>([]);
  const [selected, setSelected] = useState<LabelTemplate | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetch('/api/templates')
      .then((r) => (r.ok ? r.json() : Promise.reject(new Error(`HTTP ${r.status}`))))
      .then(setTemplates)
      .catch(() => setError('Preview server not reachable. Start it with: mvn -pl smart-label-preview-server -am spring-boot:run'));
  }, []);

  const open = async (id: string) => {
    const r = await fetch(`/api/templates/${id}`);
    setSelected(await r.json());
  };

  return (
    <div style={{ fontFamily: 'system-ui, sans-serif', padding: 24, maxWidth: 960, margin: '0 auto' }}>
      <h1>Smart Label Studio</h1>
      <p>Early scaffold. Pick a starter template to see its JSON.</p>

      {error && <p style={{ color: '#a32d2d' }}>{error}</p>}

      <ul>
        {templates.map((t) => (
          <li key={t.id}>
            <button onClick={() => open(t.id)}>{t.name}</button>
          </li>
        ))}
      </ul>

      {selected && (
        <pre style={{ background: '#f4f4f2', padding: 16, borderRadius: 8, overflow: 'auto' }}>
          {JSON.stringify(selected, null, 2)}
        </pre>
      )}
    </div>
  );
}

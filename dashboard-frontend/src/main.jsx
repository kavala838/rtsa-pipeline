import React, { useEffect, useState, useMemo } from "react";
import { createRoot } from "react-dom/client";
import { Layout, Typography, Input, Table, Card, Statistic } from "antd";

const { Header, Content, Sider } = Layout;
const { Title } = Typography;

function useSSE(url) {
  const [data, setData] = useState([]);
  useEffect(() => {
    const es = new EventSource(url);
    es.onmessage = (e) => setData((prev) => [JSON.parse(e.data), ...prev].slice(0, 100));
    es.onerror = () => es.close();
    return () => es.close();
  }, [url]);
  return data;
}

function App() {
  const metrics = useSSE("/api/metrics/stream");
  const [q, setQ] = useState("");
  const [rows, setRows] = useState([]);

  const errorRate = useMemo(() => {
    const byApp = {};
    metrics.slice(0, 50).forEach(m => {
      const app = m.app;
      byApp[app] = (byApp[app] || 0) + m.count;
    });
    return Object.entries(byApp).map(([app, count]) => ({ app, count }));
  }, [metrics]);

  async function search() {
    const res = await fetch(`/api/search?q=${encodeURIComponent(q)}`);
    const hits = await res.json();
    setRows(hits.map(h => ({ id: h._id, message: h._source?.message, level: h._source?.level, app: h._source?.app, region: h._source?.region, ts: h._source?.timestamp })));
  }

  return (
    <Layout style={{ minHeight: "100vh" }}>
      <Header style={{ color: "white" }}><Title level={3} style={{ color: "white", margin: 0 }}>RTSA: Real-Time Streaming Analytics</Title></Header>
      <Layout>
        <Sider width={320} style={{ background: "#fff", padding: 12 }}>
          <Card title="Live Error Count (per recent windows)">
            {errorRate.map((r) => (
              <div key={r.app} style={{ display:"flex", justifyContent:"space-between", marginBottom: 6 }}>
                <span>{r.app}</span>
                <Statistic value={r.count} />
              </div>
            ))}
          </Card>
          <Card style={{ marginTop: 12 }} title="Search Logs">
            <Input.Search placeholder="level:ERROR AND app:auth" enterButton onSearch={search} value={q} onChange={e=>setQ(e.target.value)} />
          </Card>
        </Sider>
        <Content style={{ padding: 12 }}>
          <Card title="Search Results">
            <Table rowKey="id" dataSource={rows} columns={[
              { title: "Time", dataIndex: "ts" },
              { title: "Level", dataIndex: "level" },
              { title: "App", dataIndex: "app" },
              { title: "Region", dataIndex: "region" },
              { title: "Message", dataIndex: "message" }
            ]}/>
          </Card>
        </Content>
      </Layout>
    </Layout>
  );
}

createRoot(document.getElementById("root")).render(<App />);

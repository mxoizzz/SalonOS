import { createFileRoute } from "@tanstack/react-router";
import { useState } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Badge } from "@/components/ui/badge";
import { PageHeader } from "@/components/page-header";
import {
  bookingTrend,
  cancellationReasons,
  heatmap,
  heatmapDays,
  heatmapHours,
  revenueDaily,
  underutilizedSlots,
} from "@/lib/mock-data";
import { Fragment } from "react";
import {
  ResponsiveContainer,
  AreaChart,
  Area,
  CartesianGrid,
  XAxis,
  YAxis,
  Tooltip,
  LineChart,
  Line,
  BarChart,
  Bar,
} from "recharts";

export const Route = createFileRoute("/_authenticated/analytics")({
  head: () => ({ meta: [{ title: "Analytics — SalonOS" }] }),
  component: Analytics,
});

function Analytics() {
  const [grain, setGrain] = useState("daily");

  return (
    <div>
      <PageHeader title="Analytics" description="Operational intelligence for the salon floor." />

      <div className="grid gap-6 lg:grid-cols-3">
        <Card className="rounded-2xl lg:col-span-2">
          <CardHeader className="flex flex-row items-center justify-between">
            <CardTitle className="font-display text-xl">Revenue</CardTitle>
            <Tabs value={grain} onValueChange={setGrain}>
              <TabsList>
                <TabsTrigger value="daily">Daily</TabsTrigger>
                <TabsTrigger value="weekly">Weekly</TabsTrigger>
                <TabsTrigger value="monthly">Monthly</TabsTrigger>
              </TabsList>
            </Tabs>
          </CardHeader>
          <CardContent>
            <div className="h-72">
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={revenueDaily}>
                  <defs>
                    <linearGradient id="rev" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="0%" stopColor="var(--color-primary)" stopOpacity={0.5} />
                      <stop offset="100%" stopColor="var(--color-primary)" stopOpacity={0} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="var(--color-border)" />
                  <XAxis dataKey="day" stroke="var(--color-muted-foreground)" fontSize={11} />
                  <YAxis stroke="var(--color-muted-foreground)" fontSize={11} />
                  <Tooltip contentStyle={{ background: "var(--color-card)", border: "1px solid var(--color-border)", borderRadius: 12 }} />
                  <Area type="monotone" dataKey="revenue" stroke="var(--color-primary)" strokeWidth={2} fill="url(#rev)" />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>

        <Card className="rounded-2xl">
          <CardHeader><CardTitle className="font-display text-xl">Underutilized slots</CardTitle></CardHeader>
          <CardContent className="space-y-3">
            {underutilizedSlots.map((u, i) => (
              <div key={i} className="rounded-xl border p-3">
                <div className="flex items-center justify-between">
                  <div>
                    <div className="font-medium">{u.day} · {u.time}</div>
                    <div className="text-xs text-muted-foreground">Recurring soft slot</div>
                  </div>
                  <Badge variant="outline" className="bg-warning/20 text-warning-foreground border-warning/40">
                    {u.occupancy}% full
                  </Badge>
                </div>
              </div>
            ))}
          </CardContent>
        </Card>
      </div>

      <div className="mt-6 grid gap-6 lg:grid-cols-2">
        <Card className="rounded-2xl">
          <CardHeader><CardTitle className="font-display text-xl">Peak hours heatmap</CardTitle></CardHeader>
          <CardContent>
            <div className="overflow-x-auto">
              <div className="inline-block min-w-full">
                <div className="grid" style={{ gridTemplateColumns: `60px repeat(${heatmapHours.length}, 1fr)` }}>
                  <div />
                  {heatmapHours.map((h) => (
                    <div key={h} className="px-1 pb-1 text-center text-[10px] text-muted-foreground">{h}</div>
                  ))}
                  {heatmap.map((row) => (
                    <Fragment key={row.day}>
                      <div className="py-1 pr-2 text-right text-xs text-muted-foreground">{row.day}</div>
                      {row.cells.map((c, i) => (
                        <div
                          key={`${row.day}-${i}`}
                          className="m-0.5 h-7 rounded"
                          style={{ background: `color-mix(in oklab, var(--color-primary) ${c.value}%, transparent)` }}
                          title={`${row.day} ${c.hour}: ${c.value}%`}
                        />
                      ))}
                    </Fragment>
                  ))}
                </div>
                <div className="mt-3 flex items-center gap-2 text-xs text-muted-foreground">
                  <span>Low</span>
                  <div className="h-2 w-32 rounded-full bg-gradient-to-r from-primary/10 via-primary/40 to-primary" />
                  <span>High</span>
                </div>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card className="rounded-2xl">
          <CardHeader><CardTitle className="font-display text-xl">30-day booking trend</CardTitle></CardHeader>
          <CardContent>
            <div className="h-64">
              <ResponsiveContainer width="100%" height="100%">
                <LineChart data={bookingTrend}>
                  <CartesianGrid strokeDasharray="3 3" stroke="var(--color-border)" />
                  <XAxis dataKey="day" stroke="var(--color-muted-foreground)" fontSize={10} interval={3} />
                  <YAxis stroke="var(--color-muted-foreground)" fontSize={11} />
                  <Tooltip contentStyle={{ background: "var(--color-card)", border: "1px solid var(--color-border)", borderRadius: 12 }} />
                  <Line type="monotone" dataKey="bookings" stroke="var(--color-chart-2)" strokeWidth={2.5} dot={false} />
                </LineChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>
      </div>

      <Card className="mt-6 rounded-2xl">
        <CardHeader><CardTitle className="font-display text-xl">Cancellation reasons</CardTitle></CardHeader>
        <CardContent>
          <div className="h-64">
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={cancellationReasons} layout="vertical" margin={{ left: 40 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="var(--color-border)" />
                <XAxis type="number" stroke="var(--color-muted-foreground)" fontSize={11} />
                <YAxis type="category" dataKey="reason" stroke="var(--color-muted-foreground)" fontSize={11} width={140} />
                <Tooltip contentStyle={{ background: "var(--color-card)", border: "1px solid var(--color-border)", borderRadius: 12 }} />
                <Bar dataKey="value" fill="var(--color-primary)" radius={[0, 8, 8, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}

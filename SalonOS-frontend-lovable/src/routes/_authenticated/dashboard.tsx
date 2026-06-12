import { createFileRoute, Link } from "@tanstack/react-router";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { PageHeader } from "@/components/page-header";
import { aiInsights, recentBookings, todayStats } from "@/lib/mock-data";
import { ArrowUpRight, CalendarDays, DollarSign, Sparkles, TrendingUp, UserPlus } from "lucide-react";
import { Progress } from "@/components/ui/progress";
import { toast } from "sonner";

export const Route = createFileRoute("/_authenticated/dashboard")({
  head: () => ({ meta: [{ title: "Dashboard — SalonOS" }] }),
  component: Dashboard,
});

function Dashboard() {
  const total = todayStats.newCustomers + todayStats.returningCustomers;
  const newPct = Math.round((todayStats.newCustomers / total) * 100);

  return (
    <div>
      <PageHeader
        title="Good morning, Avery"
        description="Here's how Lumière is performing today."
        actions={
          <Button asChild>
            <Link to="/appointments"><CalendarDays className="mr-2 h-4 w-4" />Open calendar</Link>
          </Button>
        }
      />

      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <StatCard icon={<DollarSign className="h-4 w-4" />} label="Today's revenue" value={`$${todayStats.revenue.toLocaleString()}`} delta="+12% vs yesterday" />
        <StatCard icon={<CalendarDays className="h-4 w-4" />} label="Today's bookings" value={todayStats.bookings.toString()} delta="3 walk-ins" />
        <Card className="rounded-2xl">
          <CardHeader className="pb-2">
            <CardTitle className="flex items-center gap-2 text-sm font-medium text-muted-foreground">
              <TrendingUp className="h-4 w-4" /> Occupancy
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="font-display text-3xl font-semibold">{todayStats.occupancy}%</div>
            <Progress value={todayStats.occupancy} className="mt-3 h-2" />
            <div className="mt-2 text-xs text-muted-foreground">Goal: 85%</div>
          </CardContent>
        </Card>
        <Card className="rounded-2xl">
          <CardHeader className="pb-2">
            <CardTitle className="flex items-center gap-2 text-sm font-medium text-muted-foreground">
              <UserPlus className="h-4 w-4" /> New vs returning
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="font-display text-3xl font-semibold">{todayStats.newCustomers} / {todayStats.returningCustomers}</div>
            <div className="mt-3 flex h-2 overflow-hidden rounded-full bg-muted">
              <div className="bg-primary" style={{ width: `${newPct}%` }} />
              <div className="bg-chart-2" style={{ width: `${100 - newPct}%` }} />
            </div>
            <div className="mt-2 flex justify-between text-xs text-muted-foreground">
              <span>New {newPct}%</span><span>Returning {100 - newPct}%</span>
            </div>
          </CardContent>
        </Card>
      </div>

      <div className="mt-6 grid gap-6 lg:grid-cols-3">
        <Card className="rounded-2xl lg:col-span-2 bg-gradient-to-br from-primary/8 via-accent/40 to-background border-primary/20">
          <CardHeader>
            <div className="flex items-center gap-2">
              <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-primary text-primary-foreground">
                <Sparkles className="h-4 w-4" />
              </div>
              <CardTitle className="font-display text-xl">AI Growth Assistant</CardTitle>
            </div>
          </CardHeader>
          <CardContent className="grid gap-3 sm:grid-cols-2">
            {aiInsights.map((i) => (
              <div key={i.id} className="rounded-xl border bg-card p-4">
                <div className="font-medium leading-snug">{i.title}</div>
                <p className="mt-1 text-sm text-muted-foreground">{i.body}</p>
                <Button
                  size="sm"
                  variant={i.tone === "primary" ? "default" : "secondary"}
                  className="mt-3"
                  onClick={() => toast.success(`${i.action} flow opened`)}
                >
                  {i.action}
                  <ArrowUpRight className="ml-1 h-3.5 w-3.5" />
                </Button>
              </div>
            ))}
          </CardContent>
        </Card>

        <Card className="rounded-2xl">
          <CardHeader>
            <CardTitle className="font-display text-xl">Recent bookings</CardTitle>
          </CardHeader>
          <CardContent className="space-y-3">
            {recentBookings.slice(0, 6).map((b) => (
              <div key={b.id} className="flex items-center justify-between gap-3 rounded-lg border border-transparent p-2 hover:bg-muted/60">
                <div className="min-w-0">
                  <div className="truncate text-sm font-medium">{b.customer}</div>
                  <div className="truncate text-xs text-muted-foreground">{b.service} · {b.stylist}</div>
                </div>
                <div className="flex flex-col items-end gap-1">
                  <span className="text-xs font-medium">{b.time}</span>
                  <StatusBadge status={b.status} />
                </div>
              </div>
            ))}
          </CardContent>
        </Card>
      </div>
    </div>
  );
}

function StatCard({ icon, label, value, delta }: { icon: React.ReactNode; label: string; value: string; delta: string }) {
  return (
    <Card className="rounded-2xl">
      <CardHeader className="pb-2">
        <CardTitle className="flex items-center gap-2 text-sm font-medium text-muted-foreground">
          {icon} {label}
        </CardTitle>
      </CardHeader>
      <CardContent>
        <div className="font-display text-3xl font-semibold">{value}</div>
        <div className="mt-1 text-xs text-success">{delta}</div>
      </CardContent>
    </Card>
  );
}

export function StatusBadge({ status }: { status: string }) {
  const map: Record<string, string> = {
    Completed: "bg-success/15 text-success border-success/30",
    "Checked In": "bg-primary/15 text-primary border-primary/30",
    Confirmed: "bg-secondary text-secondary-foreground",
    "No-show": "bg-warning/20 text-warning-foreground border-warning/40",
    Cancelled: "bg-destructive/15 text-destructive border-destructive/30",
  };
  return <Badge variant="outline" className={map[status] ?? ""}>{status}</Badge>;
}

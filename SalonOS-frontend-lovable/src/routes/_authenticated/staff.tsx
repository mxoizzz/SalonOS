import { createFileRoute } from "@tanstack/react-router";
import { Card, CardContent } from "@/components/ui/card";
import { Avatar, AvatarFallback } from "@/components/ui/avatar";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { PageHeader } from "@/components/page-header";
import { staff, timeOff } from "@/lib/mock-data";
import { Star, Plus, CalendarOff } from "lucide-react";
import { toast } from "sonner";

export const Route = createFileRoute("/_authenticated/staff")({
  head: () => ({ meta: [{ title: "Staff — SalonOS" }] }),
  component: StaffPage,
});

function StaffPage() {
  return (
    <div>
      <PageHeader
        title="Staff"
        description="Stylists, schedules, performance and time-off."
        actions={<Button><Plus className="mr-2 h-4 w-4" />Add stylist</Button>}
      />

      <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-3">
        {staff.map((s) => (
          <Card key={s.id} className="overflow-hidden rounded-2xl">
            <div className="h-20 bg-gradient-to-br from-primary/15 via-accent to-secondary" />
            <CardContent className="-mt-10 space-y-4 p-5">
              <Avatar className="h-20 w-20 border-4 border-card">
                <AvatarFallback className="bg-primary text-primary-foreground text-xl font-semibold">
                  {s.name.split(" ").map((p) => p[0]).slice(0, 2).join("")}
                </AvatarFallback>
              </Avatar>
              <div>
                <div className="font-display text-xl font-semibold">{s.name}</div>
                <div className="text-sm text-muted-foreground">{s.role}</div>
                <p className="mt-2 text-sm">{s.bio}</p>
              </div>

              <div className="flex flex-wrap gap-1">
                {s.specialities.map((sp) => <Badge key={sp} variant="secondary">{sp}</Badge>)}
              </div>

              <div className="grid grid-cols-3 gap-2 rounded-xl bg-muted/50 p-3 text-center">
                <Mini label="Bookings" value={s.bookings.toString()} />
                <Mini label="Revenue" value={`$${(s.revenue / 1000).toFixed(1)}k`} />
                <Mini label="Rating" value={<><Star className="mr-1 inline h-3.5 w-3.5 fill-warning text-warning" />{s.rating}</>} />
              </div>

              <div>
                <div className="mb-2 text-xs font-medium uppercase tracking-wide text-muted-foreground">Weekly schedule</div>
                <div className="grid grid-cols-7 gap-1 text-center text-[11px]">
                  {Object.entries(s.schedule).map(([d, t]) => (
                    <div key={d} className={`rounded-md py-1 ${t === "Off" ? "bg-muted text-muted-foreground" : "bg-primary/10 text-primary font-medium"}`}>
                      <div>{d}</div>
                      <div>{t}</div>
                    </div>
                  ))}
                </div>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>

      <Card className="mt-8 rounded-2xl">
        <CardContent className="p-6">
          <div className="mb-4 flex items-center justify-between">
            <div>
              <h2 className="font-display text-xl font-semibold">Leave & time-off</h2>
              <p className="text-sm text-muted-foreground">Approved out-of-office for the team.</p>
            </div>
            <Button variant="outline" onClick={() => toast.success("Time-off request opened")}>
              <CalendarOff className="mr-2 h-4 w-4" />Request time-off
            </Button>
          </div>
          <div className="space-y-2">
            {timeOff.map((t) => (
              <div key={t.id} className="flex items-center justify-between rounded-lg border p-3">
                <div>
                  <div className="font-medium">{t.staff}</div>
                  <div className="text-xs text-muted-foreground">{t.reason}</div>
                </div>
                <div className="text-sm font-medium">{t.from} → {t.to}</div>
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    </div>
  );
}

function Mini({ label, value }: { label: string; value: React.ReactNode }) {
  return (
    <div>
      <div className="font-display text-lg font-semibold">{value}</div>
      <div className="text-[10px] uppercase tracking-wide text-muted-foreground">{label}</div>
    </div>
  );
}

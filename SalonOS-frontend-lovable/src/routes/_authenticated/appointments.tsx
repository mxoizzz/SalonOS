import { createFileRoute } from "@tanstack/react-router";
import { useState } from "react";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { PageHeader } from "@/components/page-header";
import { recentBookings, services, staff } from "@/lib/mock-data";
import { StatusBadge } from "./dashboard";
import { Plus, RotateCcw, X } from "lucide-react";
import { toast } from "sonner";

export const Route = createFileRoute("/_authenticated/appointments")({
  head: () => ({ meta: [{ title: "Appointments — SalonOS" }] }),
  component: Appointments,
});

const hours = Array.from({ length: 11 }, (_, i) => 9 + i);
const weekDays = ["Mon 10", "Tue 11", "Wed 12", "Thu 13", "Fri 14", "Sat 15", "Sun 16"];

function Appointments() {
  const [view, setView] = useState("week");
  const [cancelId, setCancelId] = useState<string | null>(null);
  const [reason, setReason] = useState("");

  return (
    <div>
      <PageHeader
        title="Appointments"
        description="Day, week and month views — all live with mock data."
        actions={
          <Dialog>
            <DialogTrigger asChild>
              <Button><Plus className="mr-2 h-4 w-4" />New walk-in booking</Button>
            </DialogTrigger>
            <NewBookingDialog />
          </Dialog>
        }
      />

      <Tabs value={view} onValueChange={setView} className="mb-4">
        <TabsList>
          <TabsTrigger value="day">Day</TabsTrigger>
          <TabsTrigger value="week">Week</TabsTrigger>
          <TabsTrigger value="month">Month</TabsTrigger>
        </TabsList>
      </Tabs>

      <Card className="mb-6 overflow-hidden rounded-2xl">
        <CardContent className="p-0">
          {view === "day" && <DayView />}
          {view === "week" && <WeekView />}
          {view === "month" && <MonthView />}
        </CardContent>
      </Card>

      <Card className="rounded-2xl">
        <CardContent className="p-0">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Customer</TableHead>
                <TableHead>Service</TableHead>
                <TableHead>Stylist</TableHead>
                <TableHead>Time</TableHead>
                <TableHead>Status</TableHead>
                <TableHead className="text-right">Actions</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {recentBookings.map((b) => (
                <TableRow key={b.id}>
                  <TableCell className="font-medium">{b.customer}</TableCell>
                  <TableCell>{b.service}</TableCell>
                  <TableCell>{b.stylist}</TableCell>
                  <TableCell>{b.time}</TableCell>
                  <TableCell><StatusBadge status={b.status} /></TableCell>
                  <TableCell className="text-right">
                    <Button size="sm" variant="ghost" onClick={() => toast.info("Reschedule flow opened")}>
                      <RotateCcw className="mr-1 h-3.5 w-3.5" />Reschedule
                    </Button>
                    <Button size="sm" variant="ghost" className="text-destructive" onClick={() => setCancelId(b.id)}>
                      <X className="mr-1 h-3.5 w-3.5" />Cancel
                    </Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </CardContent>
      </Card>

      <Dialog open={!!cancelId} onOpenChange={(o) => !o && setCancelId(null)}>
        <DialogContent>
          <DialogHeader><DialogTitle>Cancel appointment</DialogTitle></DialogHeader>
          <div className="space-y-3">
            <Label>Reason</Label>
            <Select value={reason} onValueChange={setReason}>
              <SelectTrigger><SelectValue placeholder="Pick a reason" /></SelectTrigger>
              <SelectContent>
                <SelectItem value="conflict">Schedule conflict</SelectItem>
                <SelectItem value="unwell">Feeling unwell</SelectItem>
                <SelectItem value="travel">Travel</SelectItem>
                <SelectItem value="cheaper">Found a cheaper option</SelectItem>
                <SelectItem value="other">Other</SelectItem>
              </SelectContent>
            </Select>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setCancelId(null)}>Keep booking</Button>
            <Button
              variant="destructive"
              onClick={() => {
                toast.success("Appointment cancelled");
                setCancelId(null);
                setReason("");
              }}
            >
              Cancel appointment
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}

function DayView() {
  return (
    <div className="divide-y">
      {hours.map((h) => {
        const booking = recentBookings.find((b) => parseInt(b.time) % 12 + (b.time.includes("PM") && !b.time.startsWith("12") ? 12 : 0) === h);
        return (
          <div key={h} className="grid grid-cols-[80px_1fr] items-stretch">
            <div className="border-r bg-muted/40 p-3 text-xs font-medium text-muted-foreground">
              {h <= 12 ? `${h} ${h === 12 ? "PM" : "AM"}` : `${h - 12} PM`}
            </div>
            <div className="min-h-16 p-2">
              {booking && (
                <div className="rounded-lg bg-primary/10 border border-primary/30 px-3 py-2 text-sm">
                  <div className="font-medium">{booking.customer}</div>
                  <div className="text-xs text-muted-foreground">{booking.service} · {booking.stylist}</div>
                </div>
              )}
            </div>
          </div>
        );
      })}
    </div>
  );
}

function WeekView() {
  return (
    <div className="overflow-x-auto">
      <div className="grid min-w-[800px] grid-cols-[60px_repeat(7,1fr)] border-b bg-muted/40 text-xs font-medium text-muted-foreground">
        <div className="p-2" />
        {weekDays.map((d) => <div key={d} className="border-l p-2 text-center">{d}</div>)}
      </div>
      {hours.map((h) => (
        <div key={h} className="grid min-w-[800px] grid-cols-[60px_repeat(7,1fr)] border-b">
          <div className="p-2 text-xs text-muted-foreground">{h <= 12 ? `${h}a` : `${h - 12}p`}</div>
          {weekDays.map((d, i) => {
            const has = (h * 7 + i) % 5 === 0;
            const colors = ["bg-primary/15 border-primary/30", "bg-chart-2/15 border-chart-2/30", "bg-chart-4/15 border-chart-4/30"];
            return (
              <div key={d} className="min-h-14 border-l p-1">
                {has && (
                  <div className={`rounded-md border px-2 py-1 text-[11px] ${colors[(h + i) % 3]}`}>
                    <div className="font-medium truncate">{recentBookings[(h + i) % recentBookings.length].customer.split(" ")[0]}</div>
                    <div className="truncate text-muted-foreground">{recentBookings[(h + i) % recentBookings.length].service}</div>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      ))}
    </div>
  );
}

function MonthView() {
  return (
    <div className="grid grid-cols-7 gap-px bg-border">
      {["S", "M", "T", "W", "T", "F", "S"].map((d, i) => (
        <div key={i} className="bg-muted/60 p-2 text-center text-xs font-medium text-muted-foreground">{d}</div>
      ))}
      {Array.from({ length: 35 }, (_, i) => {
        const count = (i * 7) % 11;
        const day = i - 2;
        return (
          <div key={i} className="min-h-20 bg-card p-2">
            <div className={`text-xs ${day === 12 ? "rounded-full bg-primary px-1.5 py-0.5 text-primary-foreground inline-block" : "text-muted-foreground"}`}>
              {day > 0 && day <= 30 ? day : ""}
            </div>
            {day > 0 && count > 0 && (
              <div className="mt-1 text-[10px] text-muted-foreground">{count} bookings</div>
            )}
          </div>
        );
      })}
    </div>
  );
}

function NewBookingDialog() {
  return (
    <DialogContent>
      <DialogHeader><DialogTitle>New walk-in booking</DialogTitle></DialogHeader>
      <div className="grid gap-4">
        <div className="grid gap-2"><Label>Customer name</Label><Input placeholder="Jamie Cole" /></div>
        <div className="grid grid-cols-2 gap-3">
          <div className="grid gap-2">
            <Label>Service</Label>
            <Select><SelectTrigger><SelectValue placeholder="Pick a service" /></SelectTrigger>
              <SelectContent>{services.filter(s => s.active).map(s => <SelectItem key={s.id} value={s.id}>{s.name}</SelectItem>)}</SelectContent>
            </Select>
          </div>
          <div className="grid gap-2">
            <Label>Stylist</Label>
            <Select><SelectTrigger><SelectValue placeholder="Pick a stylist" /></SelectTrigger>
              <SelectContent>{staff.map(s => <SelectItem key={s.id} value={s.id}>{s.name}</SelectItem>)}</SelectContent>
            </Select>
          </div>
        </div>
        <div className="grid grid-cols-2 gap-3">
          <div className="grid gap-2"><Label>Date</Label><Input type="date" /></div>
          <div className="grid gap-2"><Label>Time</Label><Input type="time" /></div>
        </div>
      </div>
      <DialogFooter>
        <Button onClick={() => toast.success("Walk-in booking added")}>Create booking</Button>
      </DialogFooter>
    </DialogContent>
  );
}

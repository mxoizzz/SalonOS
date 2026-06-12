import { createFileRoute } from "@tanstack/react-router";
import { useMemo, useState } from "react";
import { Card, CardContent } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Sheet, SheetContent, SheetHeader, SheetTitle } from "@/components/ui/sheet";
import { Avatar, AvatarFallback } from "@/components/ui/avatar";
import { Button } from "@/components/ui/button";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { PageHeader } from "@/components/page-header";
import { customers, type Segment } from "@/lib/mock-data";
import { Search } from "lucide-react";

export const Route = createFileRoute("/_authenticated/customers")({
  head: () => ({ meta: [{ title: "Customers — SalonOS" }] }),
  component: Customers,
});

const segMeta: Record<Segment, { label: string; cls: string }> = {
  new: { label: "New", cls: "bg-chart-2/15 text-chart-2 border-chart-2/30" },
  loyal: { label: "Loyal", cls: "bg-success/15 text-success border-success/30" },
  "at-risk": { label: "At-risk", cls: "bg-warning/20 text-warning-foreground border-warning/40" },
  lost: { label: "Lost", cls: "bg-destructive/15 text-destructive border-destructive/30" },
};

function Customers() {
  const [q, setQ] = useState("");
  const [seg, setSeg] = useState<string>("all");
  const [open, setOpen] = useState<string | null>(null);

  const filtered = useMemo(
    () =>
      customers.filter(
        (c) =>
          (seg === "all" || c.segment === seg) &&
          (c.name.toLowerCase().includes(q.toLowerCase()) || c.contact.toLowerCase().includes(q.toLowerCase())),
      ),
    [q, seg],
  );

  const selected = customers.find((c) => c.id === open);

  return (
    <div>
      <PageHeader title="Customer CRM" description="Segment, search and engage your client base." />

      <Card className="mb-4 rounded-2xl">
        <CardContent className="flex flex-col gap-3 p-4 sm:flex-row">
          <div className="relative flex-1">
            <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
            <Input placeholder="Search by name or contact" value={q} onChange={(e) => setQ(e.target.value)} className="pl-9" />
          </div>
          <Select value={seg} onValueChange={setSeg}>
            <SelectTrigger className="sm:w-48"><SelectValue /></SelectTrigger>
            <SelectContent>
              <SelectItem value="all">All segments</SelectItem>
              <SelectItem value="new">New</SelectItem>
              <SelectItem value="loyal">Loyal</SelectItem>
              <SelectItem value="at-risk">At-risk</SelectItem>
              <SelectItem value="lost">Lost</SelectItem>
            </SelectContent>
          </Select>
        </CardContent>
      </Card>

      <Card className="rounded-2xl">
        <CardContent className="p-0">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Name</TableHead>
                <TableHead>Contact</TableHead>
                <TableHead>Last visit</TableHead>
                <TableHead>Days since</TableHead>
                <TableHead>LTV</TableHead>
                <TableHead>Segment</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {filtered.map((c) => (
                <TableRow key={c.id} className="cursor-pointer" onClick={() => setOpen(c.id)}>
                  <TableCell className="font-medium">{c.name}</TableCell>
                  <TableCell className="text-muted-foreground">{c.contact}</TableCell>
                  <TableCell>{c.lastVisit}</TableCell>
                  <TableCell>{c.daysSince}d</TableCell>
                  <TableCell>${c.ltv.toLocaleString()}</TableCell>
                  <TableCell><Badge variant="outline" className={segMeta[c.segment].cls}>{segMeta[c.segment].label}</Badge></TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </CardContent>
      </Card>

      <Sheet open={!!selected} onOpenChange={(o) => !o && setOpen(null)}>
        <SheetContent className="w-full overflow-y-auto sm:max-w-lg">
          {selected && (
            <>
              <SheetHeader>
                <SheetTitle className="sr-only">Customer profile</SheetTitle>
              </SheetHeader>
              <div className="space-y-6 pt-2">
                <div className="flex items-center gap-4">
                  <Avatar className="h-16 w-16">
                    <AvatarFallback className="bg-primary text-primary-foreground text-lg font-semibold">
                      {selected.name.split(" ").map((p) => p[0]).slice(0, 2).join("")}
                    </AvatarFallback>
                  </Avatar>
                  <div>
                    <div className="font-display text-xl font-semibold">{selected.name}</div>
                    <div className="text-sm text-muted-foreground">{selected.contact}</div>
                    <Badge variant="outline" className={`mt-2 ${segMeta[selected.segment].cls}`}>{segMeta[selected.segment].label}</Badge>
                  </div>
                </div>

                <div className="grid grid-cols-3 gap-3">
                  <Stat label="LTV" value={`$${selected.ltv.toLocaleString()}`} />
                  <Stat label="Last visit" value={`${selected.daysSince}d ago`} />
                  <Stat label="Visits" value={Math.max(1, Math.round(selected.ltv / 120)).toString()} />
                </div>

                <div>
                  <div className="mb-2 text-sm font-medium">Service preferences</div>
                  <div className="flex flex-wrap gap-2">
                    {selected.preferences.map((p) => <Badge key={p} variant="secondary">{p}</Badge>)}
                  </div>
                </div>

                <div>
                  <div className="mb-2 text-sm font-medium">Visit history</div>
                  <div className="space-y-2">
                    {[
                      { d: selected.lastVisit, s: selected.preferences[0] ?? "Cut & Style", st: "Maya", p: 145 },
                      { d: "2026-04-29", s: "Olaplex Treatment", st: "Jules", p: 95 },
                      { d: "2026-03-12", s: selected.preferences[1] ?? "Root Touch-up", st: "Maya", p: 85 },
                      { d: "2026-02-04", s: "Cut & Style", st: "Imani", p: 95 },
                    ].map((v, i) => (
                      <div key={i} className="flex items-center justify-between rounded-lg border p-3 text-sm">
                        <div>
                          <div className="font-medium">{v.s}</div>
                          <div className="text-xs text-muted-foreground">{v.d} · {v.st}</div>
                        </div>
                        <div className="font-medium">${v.p}</div>
                      </div>
                    ))}
                  </div>
                </div>

                <div className="flex gap-2">
                  <Button className="flex-1">Book appointment</Button>
                  <Button variant="outline" className="flex-1">Send message</Button>
                </div>
              </div>
            </>
          )}
        </SheetContent>
      </Sheet>
    </div>
  );
}

function Stat({ label, value }: { label: string; value: string }) {
  return (
    <div className="rounded-xl border bg-card p-3">
      <div className="text-xs text-muted-foreground">{label}</div>
      <div className="font-display text-lg font-semibold">{value}</div>
    </div>
  );
}

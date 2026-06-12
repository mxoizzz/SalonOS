import { createFileRoute } from "@tanstack/react-router";
import { useState } from "react";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Switch } from "@/components/ui/switch";
import { Badge } from "@/components/ui/badge";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { PageHeader } from "@/components/page-header";
import { services as initial } from "@/lib/mock-data";
import { Plus } from "lucide-react";
import { toast } from "sonner";

export const Route = createFileRoute("/_authenticated/services")({
  head: () => ({ meta: [{ title: "Services — SalonOS" }] }),
  component: ServicesPage,
});

function ServicesPage() {
  const [data, setData] = useState(initial);

  return (
    <div>
      <PageHeader
        title="Services"
        description="The menu your clients see — and what your team delivers."
        actions={
          <Dialog>
            <DialogTrigger asChild><Button><Plus className="mr-2 h-4 w-4" />Add service</Button></DialogTrigger>
            <ServiceDialog onSave={() => toast.success("Service saved")} />
          </Dialog>
        }
      />

      <Card className="rounded-2xl">
        <CardContent className="p-0">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead>Service</TableHead>
                <TableHead>Price</TableHead>
                <TableHead>Duration</TableHead>
                <TableHead>Stylists</TableHead>
                <TableHead>Status</TableHead>
                <TableHead className="text-right">Active</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {data.map((s) => (
                <TableRow key={s.id}>
                  <TableCell className="font-medium">{s.name}</TableCell>
                  <TableCell>${s.price}</TableCell>
                  <TableCell>{s.duration} min</TableCell>
                  <TableCell>
                    <div className="flex flex-wrap gap-1">
                      {s.stylists.map((st) => <Badge key={st} variant="secondary">{st}</Badge>)}
                    </div>
                  </TableCell>
                  <TableCell>
                    {s.active ? <Badge className="bg-success/15 text-success border-success/30" variant="outline">Active</Badge>
                      : <Badge variant="outline" className="text-muted-foreground">Inactive</Badge>}
                  </TableCell>
                  <TableCell className="text-right">
                    <Switch
                      checked={s.active}
                      onCheckedChange={(v) => setData((arr) => arr.map((x) => x.id === s.id ? { ...x, active: v } : x))}
                    />
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </CardContent>
      </Card>
    </div>
  );
}

function ServiceDialog({ onSave }: { onSave: () => void }) {
  return (
    <DialogContent>
      <DialogHeader><DialogTitle>Add service</DialogTitle></DialogHeader>
      <div className="grid gap-4">
        <div className="grid gap-2"><Label>Name</Label><Input placeholder="Glow Facial" /></div>
        <div className="grid grid-cols-2 gap-3">
          <div className="grid gap-2"><Label>Price ($)</Label><Input type="number" defaultValue={120} /></div>
          <div className="grid gap-2"><Label>Duration (min)</Label><Input type="number" defaultValue={60} /></div>
        </div>
        <div className="grid gap-2"><Label>Assigned stylists (comma separated)</Label><Input placeholder="Maya, Jules" /></div>
      </div>
      <DialogFooter><Button onClick={onSave}>Save service</Button></DialogFooter>
    </DialogContent>
  );
}

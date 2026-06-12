import { createFileRoute } from "@tanstack/react-router";
import { useState } from "react";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Dialog, DialogContent, DialogFooter, DialogHeader, DialogTitle, DialogTrigger } from "@/components/ui/dialog";
import { PageHeader } from "@/components/page-header";
import { flashDeals, underutilizedSlots } from "@/lib/mock-data";
import { Slider } from "@/components/ui/slider";
import { Sparkles, Zap, Check } from "lucide-react";
import { toast } from "sonner";

export const Route = createFileRoute("/_authenticated/flash-deals")({
  head: () => ({ meta: [{ title: "Flash Deals — SalonOS" }] }),
  component: FlashDeals,
});

function FlashDeals() {
  const [open, setOpen] = useState(false);
  const [step, setStep] = useState(1);
  const [slot, setSlot] = useState<string | null>(null);
  const [discount, setDiscount] = useState([25]);

  const reset = () => { setStep(1); setSlot(null); setDiscount([25]); };

  return (
    <div>
      <PageHeader
        title="Flash Deals"
        description="Fill soft slots with limited-time offers."
        actions={
          <Dialog open={open} onOpenChange={(o) => { setOpen(o); if (!o) reset(); }}>
            <DialogTrigger asChild><Button><Zap className="mr-2 h-4 w-4" />Create flash deal</Button></DialogTrigger>
            <DialogContent className="sm:max-w-lg">
              <DialogHeader>
                <DialogTitle>Create flash deal — step {step} of 3</DialogTitle>
              </DialogHeader>

              {step === 1 && (
                <div className="space-y-2">
                  <p className="text-sm text-muted-foreground">Pick an empty or under-booked slot:</p>
                  <div className="space-y-2">
                    {underutilizedSlots.map((u) => (
                      <button
                        key={`${u.day}-${u.time}`}
                        onClick={() => setSlot(`${u.day} · ${u.time}`)}
                        className={`flex w-full items-center justify-between rounded-xl border p-3 text-left transition ${
                          slot === `${u.day} · ${u.time}` ? "border-primary bg-primary/5" : "hover:bg-muted/40"
                        }`}
                      >
                        <div>
                          <div className="font-medium">{u.day} · {u.time}</div>
                          <div className="text-xs text-muted-foreground">{u.occupancy}% occupancy</div>
                        </div>
                        {slot === `${u.day} · ${u.time}` && <Check className="h-4 w-4 text-primary" />}
                      </button>
                    ))}
                  </div>
                </div>
              )}

              {step === 2 && (
                <div className="space-y-4">
                  <div className="rounded-xl bg-gradient-to-br from-primary/10 to-accent/40 p-4">
                    <div className="flex items-center gap-2 text-sm font-medium">
                      <Sparkles className="h-4 w-4 text-primary" /> AI suggestion
                    </div>
                    <p className="mt-1 text-sm text-muted-foreground">
                      For <span className="font-medium text-foreground">{slot}</span>, a <span className="font-medium text-foreground">25% discount</span> historically fills 6–8 chairs and recovers ~$420 in revenue without devaluing your brand.
                    </p>
                  </div>
                  <div>
                    <div className="mb-2 flex items-center justify-between text-sm">
                      <span className="font-medium">Discount</span>
                      <Badge variant="outline">{discount[0]}% off</Badge>
                    </div>
                    <Slider value={discount} onValueChange={setDiscount} min={5} max={50} step={5} />
                  </div>
                </div>
              )}

              {step === 3 && (
                <div className="space-y-3">
                  <div className="rounded-xl border p-4">
                    <div className="text-sm text-muted-foreground">Slot</div>
                    <div className="font-medium">{slot}</div>
                  </div>
                  <div className="rounded-xl border p-4">
                    <div className="text-sm text-muted-foreground">Discount</div>
                    <div className="font-medium">{discount[0]}% off all services</div>
                  </div>
                  <div className="rounded-xl border p-4">
                    <div className="text-sm text-muted-foreground">Channels</div>
                    <div className="font-medium">In-app banner, WhatsApp broadcast, SMS</div>
                  </div>
                </div>
              )}

              <DialogFooter>
                {step > 1 && <Button variant="outline" onClick={() => setStep((s) => s - 1)}>Back</Button>}
                {step < 3 ? (
                  <Button disabled={step === 1 && !slot} onClick={() => setStep((s) => s + 1)}>Next</Button>
                ) : (
                  <Button onClick={() => { toast.success("Flash deal published"); setOpen(false); reset(); }}>
                    Publish flash deal
                  </Button>
                )}
              </DialogFooter>
            </DialogContent>
          </Dialog>
        }
      />

      <div className="grid gap-4 md:grid-cols-2">
        {flashDeals.map((d) => (
          <Card key={d.id} className="rounded-2xl">
            <CardContent className="p-5">
              <div className="flex items-start justify-between">
                <div>
                  <Badge variant="outline" className={d.status === "Active" ? "bg-success/15 text-success border-success/30" : "text-muted-foreground"}>
                    {d.status}
                  </Badge>
                  <div className="mt-3 font-display text-xl font-semibold">{d.slot}</div>
                  <div className="text-sm text-muted-foreground">{d.discount}% off all services</div>
                </div>
                <div className="text-right">
                  <div className="font-display text-3xl font-semibold text-primary">{d.discount}%</div>
                  <div className="text-xs text-muted-foreground">off</div>
                </div>
              </div>

              <div className="mt-4">
                <div className="mb-1 flex justify-between text-xs text-muted-foreground">
                  <span>{d.booked} of {d.capacity} claimed</span>
                  <span>{Math.round((d.booked / d.capacity) * 100)}%</span>
                </div>
                <div className="h-2 overflow-hidden rounded-full bg-muted">
                  <div className="h-full bg-primary" style={{ width: `${(d.booked / d.capacity) * 100}%` }} />
                </div>
              </div>

              {d.status === "Active" && d.booked > 0 && (
                <div className="mt-4 flex items-center gap-2 rounded-lg bg-primary/5 px-3 py-2 text-xs">
                  <span className="relative flex h-2 w-2">
                    <span className="absolute inline-flex h-full w-full animate-ping rounded-full bg-primary opacity-75" />
                    <span className="relative inline-flex h-2 w-2 rounded-full bg-primary" />
                  </span>
                  Live — just booked by Naomi C. · 2 min ago
                </div>
              )}
            </CardContent>
          </Card>
        ))}
      </div>
    </div>
  );
}

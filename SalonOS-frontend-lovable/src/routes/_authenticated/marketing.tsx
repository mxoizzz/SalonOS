import { createFileRoute } from "@tanstack/react-router";
import { useState } from "react";
import { Card, CardContent } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Textarea } from "@/components/ui/textarea";
import { PageHeader } from "@/components/page-header";
import { marketingTemplates } from "@/lib/mock-data";
import { Sparkles, Copy, Send, MessageCircle, Smartphone } from "lucide-react";
import { toast } from "sonner";

export const Route = createFileRoute("/_authenticated/marketing")({
  head: () => ({ meta: [{ title: "Marketing — SalonOS" }] }),
  component: Marketing,
});

function Marketing() {
  const [templates, setTemplates] = useState(marketingTemplates);

  const regenerate = (id: string) => {
    const variants = [
      "Hey {name} ✨ Just opened a special window for you — limited spots, premium care, member pricing. Tap to claim.",
      "{name}, we saved a chair for you. Treat yourself this week and save 20% — only a few openings left.",
      "Hi {name} 💕 Our stylists have something special this week. Want first access?",
    ];
    setTemplates((arr) =>
      arr.map((t) => (t.id === id ? { ...t, body: variants[Math.floor(Math.random() * variants.length)] } : t)),
    );
    toast.success("New copy generated");
  };

  return (
    <div>
      <PageHeader
        title="Marketing"
        description="AI-crafted messages for WhatsApp & SMS — promos, flash deals, re-engagement."
      />

      <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-3">
        {templates.map((t) => (
          <Card key={t.id} className="rounded-2xl">
            <CardContent className="space-y-4 p-5">
              <div className="flex items-center justify-between">
                <Badge variant="secondary" className="gap-1">
                  {t.channel === "WhatsApp" ? <MessageCircle className="h-3 w-3" /> : <Smartphone className="h-3 w-3" />}
                  {t.channel}
                </Badge>
                <Badge variant="outline">{t.kind}</Badge>
              </div>

              <div>
                <div className="font-display text-lg font-semibold">{t.title}</div>
              </div>

              <Textarea
                value={t.body}
                onChange={(e) => setTemplates((arr) => arr.map((x) => x.id === t.id ? { ...x, body: e.target.value } : x))}
                rows={5}
                className="resize-none rounded-xl"
              />

              <div className="flex gap-2">
                <Button variant="outline" className="flex-1" onClick={() => regenerate(t.id)}>
                  <Sparkles className="mr-2 h-4 w-4" />Generate
                </Button>
                <Button variant="ghost" size="icon" onClick={() => { navigator.clipboard?.writeText(t.body); toast.success("Copied"); }}>
                  <Copy className="h-4 w-4" />
                </Button>
                <Button onClick={() => toast.success(`Sent via ${t.channel} (simulated)`)}>
                  <Send className="mr-2 h-4 w-4" />Send
                </Button>
              </div>
            </CardContent>
          </Card>
        ))}
      </div>
    </div>
  );
}

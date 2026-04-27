import Stripe from "npm:stripe@14.0.0";
import { createClient } from "npm:@supabase/supabase-js";

const stripe = new Stripe(Deno.env.get("STRIPE_SECRET_KEY")!, {
  apiVersion: "2023-10-16",
});

const supabase = createClient(
  Deno.env.get("SUPABASE_URL")!,
  Deno.env.get("SUPABASE_SERVICE_ROLE_KEY")!
);

Deno.serve(async (req) => {
  const sig = req.headers.get("stripe-signature")!;
  const body = await req.text();

  let event;

  try {
    event = stripe.webhooks.constructEvent(
      body,
      sig,
      Deno.env.get("STRIPE_WEBHOOK_SECRET")!
    );
  } catch (err) {
    return new Response("Webhook Error", { status: 400 });
  }

  switch (event.type) {
    case "checkout.session.completed":
      const session = event.data.object;

      await supabase
        .from("agencies")
        .update({
          subscription_status: "active",
          subscription_expiry: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000),
        })
        .eq("id", session.client_reference_id);
      break;

    case "customer.subscription.deleted":
      await supabase
        .from("agencies")
        .update({ subscription_status: "expired" })
        .eq("stripe_customer_id", event.data.object.customer);
      break;

    case "invoice.payment_failed":
      await supabase
        .from("agencies")
        .update({ subscription_status: "past_due" })
        .eq("stripe_customer_id", event.data.object.customer);
      break;
  }

  return new Response("OK");
});
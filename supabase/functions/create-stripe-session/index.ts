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
  const { agency_id } = await req.json();

  const { data: agency } = await supabase
    .from("agencies")
    .select("*")
    .eq("id", agency_id)
    .single();

  let customerId = agency.stripe_customer_id;

  if (!customerId) {
    const customer = await stripe.customers.create({
      email: agency.email,
    });

    customerId = customer.id;

    await supabase
      .from("agencies")
      .update({ stripe_customer_id: customerId })
      .eq("id", agency_id);
  }

  const session = await stripe.checkout.sessions.create({
    customer: customerId,
    mode: "subscription",
    line_items: [
      {
        price: Deno.env.get("STRIPE_PRICE_ID"),
        quantity: 1,
      },
    ],
    success_url: "umrahcalc://success",
    cancel_url: "umrahcalc://cancel",
    client_reference_id: agency_id,
  });

  return new Response(JSON.stringify({ url: session.url }), {
    headers: { "Content-Type": "application/json" },
  });
});
import { serve } from "https://deno.land/std@0.168.0/http/server.ts"
import { createClient } from "https://esm.sh/@supabase/supabase-js@2.10.0"
import Stripe from "https://esm.sh/stripe@11.16.0"

const stripe = new Stripe(Deno.env.get("STRIPE_SECRET_KEY") || "", {
  apiVersion: "2022-11-15",
  httpClient: Stripe.createFetchHttpClient(),
})

const supabaseUrl = Deno.env.get("SUPABASE_URL") || ""
const supabaseServiceKey = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY") || ""
const supabase = createClient(supabaseUrl, supabaseServiceKey)

serve(async (req) => {
  const { agencyId, planId, successUrl, cancelUrl } = await req.json()

  try {
    // 1. Get Agency details
    const { data: agency, error: agencyError } = await supabase
      .from("agencies")
      .select("email, stripe_customer_id")
      .eq("id", agencyId)
      .single()

    if (agencyError || !agency) throw new Error("Agency not found")

    let customerId = agency.stripe_customer_id

    // 2. Create Stripe Customer if not exists
    if (!customerId) {
      const customer = await stripe.customers.create({
        email: agency.email,
        metadata: { agencyId },
      })
      customerId = customer.id
      await supabase
        .from("agencies")
        .update({ stripe_customer_id: customerId })
        .eq("id", agencyId)
    }

    // 3. Create Checkout Session
    const session = await stripe.checkout.sessions.create({
      customer: customerId,
      line_items: [
        {
          price: planId, // e.g., price_H5ggv...
          quantity: 1,
        },
      ],
      mode: "subscription",
      success_url: successUrl,
      cancel_url: cancelUrl,
      subscription_data: {
        metadata: { agencyId },
      },
    })

    return new Response(JSON.stringify({ url: session.url }), {
      headers: { "Content-Type": "application/json" },
      status: 200,
    })
  } catch (error) {
    return new Response(JSON.stringify({ error: error.message }), {
      headers: { "Content-Type": "application/json" },
      status: 400,
    })
  }
})

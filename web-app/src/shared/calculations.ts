/**
 * Shared Calculation Logic
 * Enforces business logic consistency across the platform.
 */

export const calculations = {
  /**
   * Requirement: perPerson = (totalPKR / pax) + (ticketPKR / pax)
   * Formula strictly follows: (A / P) + (B / P)
   * 
   * @param totalPkr - Total travel cost in PKR
   * @param ticketPkr - Total ticket cost for all PAX
   * @param pax - Number of persons
   * @returns Cost per person rounded to 2 decimal places
   */
  calculatePerPerson: (totalPkr: number, ticketPkr: number, pax: number): number => {
    if (pax <= 0) return 0;
    
    const perPersonTravel = totalPkr / pax;
    const perPersonTicket = ticketPkr / pax;
    
    // Using toFixed(2) to ensure consistent rounding with mobile BigDecimal
    return Number((perPersonTravel + perPersonTicket).toFixed(2));
  }
};

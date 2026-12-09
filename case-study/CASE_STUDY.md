# Case Study Scenarios to discuss

## Scenario 1: Cost Allocation and Tracking
**Situation**: The company needs to track and allocate costs accurately across different Warehouses and Stores. The costs include labor, inventory, transportation, and overhead expenses.

**Task**: Discuss the challenges in accurately tracking and allocating costs in a fulfillment environment. Think about what are important considerations for this, what are previous experiences that you have you could related to this problem and elaborate some questions and considerations

**Questions you may have and considerations:**

To allocate costs accurately, I would first understand how costs are currently recorded, which systems contain the data, and how the business wants to view profitability across Warehouses and Stores.

- **Cost categories:** Separate direct costs (labor, handling, storage, transportation) from indirect or shared overhead costs.
- **Allocation rules:** Assign direct costs to the location where they occur. For shared costs, agree on a transparent allocation driver such as order volume, units handled, storage space, labor hours, or distance travelled.
- **Data quality:** Check that transactions use consistent Warehouse, Store, product, and cost-category identifiers, and define who owns each data source.
- **Timing and reconciliation:** Decide how frequently costs are captured and how operational records are reconciled with finance records.
- **Visibility:** Provide reports showing total cost and useful unit measures, such as cost per order, cost per unit handled, or transportation cost per delivery.

Questions I would ask:
- Which cost categories are in scope, and which are excluded?
- Which costs are directly attributable and which are shared?
- What allocation drivers does Finance consider fair and auditable?
- What systems currently hold labor, inventory, transport, and overhead data?
- How often do managers need updated cost information?

I would begin with a small set of agreed cost definitions and allocation rules, validate them with Finance and Operations, and then expand the reporting. This helps make comparisons between locations meaningful and supports decisions based on reliable information.

## Scenario 2: Cost Optimization Strategies
**Situation**: The company wants to identify and implement cost optimization strategies for its fulfillment operations. The goal is to reduce overall costs without compromising service quality.

**Task**: Discuss potential cost optimization strategies for fulfillment operations and expected outcomes from that. How would you identify, prioritize and implement these strategies?

**Questions you may have and considerations:**
**Questions you may have and considerations:**

I would start by establishing a baseline of current fulfillment costs and service performance. Cost reduction should not be treated as successful if it causes slower deliveries, stock-outs, or lower customer satisfaction.

- **Warehouse utilization:** Review storage capacity, space utilization, throughput, and handling effort. Identify underused capacity and avoid unnecessary movement of inventory.
- **Inventory management:** Improve demand forecasting and replenishment to reduce excess stock, obsolescence, and avoidable storage costs.
- **Transportation:** Review route planning, vehicle utilization, delivery consolidation, carrier rates, and empty or partially loaded trips.
- **Labor and processes:** Compare staffing levels with workload patterns and identify repetitive tasks that could be simplified or automated.
- **Supplier and operating costs:** Review contracts, service levels, energy usage, and maintenance costs.

I would prioritize opportunities using expected savings, implementation cost, operational risk, time to deliver, and impact on service quality. I would test the most promising changes in a pilot location, compare results against the baseline, and scale only when the benefits are demonstrated.

Questions I would ask:
- Which cost categories have increased most, and why?
- What service levels must not be compromised?
- Where are capacity constraints or underutilized resources?
- Which savings can be measured reliably, and over what period?
- What investment or process change is required to achieve the savings?

The expected outcome is lower cost per order or unit handled, better use of warehouse and transport capacity, and sustained service performance.

## Scenario 3: Integration with Financial Systems
**Situation**: The Cost Control Tool needs to integrate with existing financial systems to ensure accurate and timely cost data. The integration should support real-time data synchronization and reporting.

**Task**: Discuss the importance of integrating the Cost Control Tool with financial systems. What benefits the company would have from that and how would you ensure seamless integration and data synchronization?

**Questions you may have and considerations:**
**Questions you may have and considerations:**

Integration is important because the Cost Control Tool needs consistent operational and financial information to provide trustworthy cost reporting. It can reduce manual reconciliation and give managers a clearer view of the financial impact of fulfillment activity.

- **Systems and ownership:** Identify the financial or ERP systems involved and decide which system is the source of truth for each data element.
- **Common identifiers:** Agree on consistent identifiers for Warehouses, Stores, cost centers, suppliers, and transactions so records can be matched correctly.
- **Synchronization:** Confirm which information needs near-real-time updates and which can be transferred in scheduled batches.
- **Reliability:** Use unique transaction references to prevent duplicates, and provide retries, error logging, and reconciliation for failed or delayed messages.
- **Security and auditability:** Apply authentication, authorization, appropriate data access, and audit trails for financial changes.
- **Monitoring:** Track synchronization delays, rejected records, duplicate transactions, and unresolved discrepancies.

Questions I would ask:
- Which finance or ERP platforms are currently used?
- Are APIs, events, or file-based interfaces available?
- What is the required synchronization frequency?
- How are corrections, reversals, and duplicate transactions handled?
- Who is responsible for resolving reconciliation differences?

I would define the integration contract and data ownership first, then implement and test the integration with monitoring and reconciliation. This supports accurate reporting, timely financial information, and confidence in the data used for decisions.

## Scenario 4: Budgeting and Forecasting
**Situation**: The company needs to develop budgeting and forecasting capabilities for its fulfillment operations. The goal is to predict future costs and allocate resources effectively.

**Task**: Discuss the importance of budgeting and forecasting in fulfillment operations and what would you take into account designing a system to support accurate budgeting and forecasting?

**Questions you may have and considerations:**
**Questions you may have and considerations:**

Budgeting and forecasting help the company anticipate fulfillment costs, plan capacity, and identify potential overspending before it becomes a problem. The system should combine historical actuals with operational drivers rather than simply extrapolating previous totals.

- **Historical baseline:** Review previous labor, storage, inventory handling, transportation, utilities, and overhead costs.
- **Business drivers:** Consider order volumes, product mix, seasonality, expected demand, warehouse capacity, staffing, and delivery distances.
- **Budget ownership:** Define budgets by cost category and by Warehouse or Store, with clear owners and approval responsibilities.
- **Actual versus budget:** Compare actual spending with approved budgets, explain variances, and alert the responsible managers when thresholds are exceeded.
- **Scenario planning:** Allow users to model changes such as increased demand, fuel prices, labor rates, or a new Warehouse.
- **Forecast updates:** Define how often forecasts are refreshed and how assumptions are reviewed.

Questions I would ask:
- What planning horizon is required: monthly, quarterly, or annually?
- Which historical data is reliable and available?
- Which operational factors have the strongest effect on cost?
- Who prepares, reviews, and approves budgets?
- What variance thresholds should trigger investigation?

I would start with a transparent baseline and a small number of measurable drivers, then validate forecast accuracy against actual results over time. This makes budgeting more useful for resource planning and early cost control.

## Scenario 5: Cost Control in Warehouse Replacement
**Situation**: The company is planning to replace an existing Warehouse with a new one. The new Warehouse will reuse the Business Unit Code of the old Warehouse. The old Warehouse will be archived, but its cost history must be preserved.

**Task**: Discuss the cost control aspects of replacing a Warehouse. Why is it important to preserve cost history and how this relates to keeping the new Warehouse operation within budget?

**Questions you may have and considerations:**
**Questions you may have and considerations:**

When a Warehouse is replaced, the old and new operational records must remain distinguishable even though they share the same Business Unit Code. The old Warehouse should be archived rather than deleted so its cost history remains available for audit, reporting, and comparison.

- **Preserve identity and history:** Keep a unique internal identifier for each Warehouse record, along with the shared Business Unit Code, replacement date, and a reference between the old and new records.
- **Keep historical costs attached:** Past labor, inventory handling, transportation, maintenance, and overhead transactions should remain linked to the old Warehouse record. They should not be reassigned to the new Warehouse.
- **Establish the replacement baseline:** Record the old Warehouse's operating costs and service performance before replacement so they can be compared with the new operation.
- **Plan transition costs:** Include relocation, setup, equipment, temporary storage, duplicate running costs, and any service disruption in the replacement budget.
- **Monitor the new Warehouse:** Track actual costs against the approved budget after go-live and compare cost per order, capacity utilization, and service levels with the previous operation.
- **Maintain auditability:** Ensure reports can show both the history for the Business Unit Code and the separate cost history for each Warehouse instance.

Questions I would ask:
- What is the reason for replacement, and what benefits are expected?
- What one-time transition and setup costs are anticipated?
- How will historical transactions be linked to the archived Warehouse?
- Which internal identifier distinguishes the old Warehouse from the replacement?
- What budget, timeline, and service levels have been approved?
- How will actual costs and benefits be measured after the new Warehouse starts operating?

Preserving the old Warehouse's cost history prevents loss of financial and audit information. It also provides a fair comparison between the old and new operations, helps identify whether the replacement delivers the expected savings, and supports keeping the new Warehouse within budget.

## Instructions for Candidates
Before starting the case study, read the [BRIEFING.md](BRIEFING.md) to quickly understand the domain, entities, business rules, and other relevant details.

**Analyze the Scenarios**: Carefully analyze each scenario and consider the tasks provided. To make informed decisions about the project's scope and ensure valuable outcomes, what key information would you seek to gather before defining the boundaries of the work? Your goal is to bridge technical aspects with business value, bringing a high level discussion; no need to deep dive.

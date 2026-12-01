package com.assistant.orchestrator

import com.assistant.core.model.AskReason
import com.assistant.core.model.DenyReason
import com.assistant.core.model.Egress
import com.assistant.core.model.Idempotency
import com.assistant.core.model.Label
import com.assistant.core.model.PlanStep
import com.assistant.core.model.PolicyDecision
import com.assistant.core.model.PolicyEnvironment
import com.assistant.core.model.ResolvedCall
import com.assistant.core.model.RiskTier
import com.assistant.core.model.Sensitivity
import com.assistant.core.model.StepId
import com.assistant.core.model.StepKind
import com.assistant.core.model.TaskBudget
import com.assistant.core.model.TaskId
import com.assistant.core.model.ToolSpec
import com.assistant.core.model.Trust
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PolicyGateTest {
    private val gate = PolicyGate()
    private val taskId = TaskId("t1")
    private val stepId = StepId("s1")

    private fun baseEnv(kill: Boolean = false) = PolicyEnvironment(
        killSwitchActive = kill,
        toolCallsUsed = 0,
        wallTimeElapsedMs = 100L,
        tokensUsed = 0,
        costMicrosUsed = 0L,
        budget = TaskBudget(),
        hostAllowlist = setOf("example.com"),
    )

    private fun spec(
        name: String = "web.fetch",
        risk: RiskTier = RiskTier.READ,
        egress: Egress = Egress.NETWORK,
    ) = ToolSpec(
        name = name,
        description = "test",
        inputSchemaJson = "{}",
        outputSchemaJson = "{}",
        risk = risk,
        maxSensitivityRead = Sensitivity.PUBLIC,
        outputTrust = Trust.EXTERNAL,
        egress = egress,
        idempotency = Idempotency.PURE,
        timeoutMs = 5_000L,
    )

    private fun step(toolName: String = "web.fetch", risk: RiskTier = RiskTier.READ) = PlanStep(
        id = stepId,
        taskId = taskId,
        orderIndex = 0,
        kind = StepKind.TOOL,
        toolName = toolName,
        argsTemplateJson = """{"url":"https://example.com"}""",
        argsTemplateHash = "h",
        riskTier = risk,
        idempotencyKey = "k1",
    )

    @Test
    fun `kill switch denies immediately`() {
        val s = spec()
        val call = ResolvedCall(taskId, stepId, s, """{"url":"https://example.com"}""", Label.USER_PUBLIC, "h", "k1", true)
        val res = gate.decide(call, step(), baseEnv(kill = true))
        assertEquals(DenyReason.KILLED, (res as PolicyDecision.Deny).reason)
    }

    @Test
    fun `private data flowing to network egress asks EXFIL_RISK`() {
        val s = spec(name = "web.fetch", risk = RiskTier.READ, egress = Egress.NETWORK)
        val privLabel = Label(Trust.USER, Sensitivity.PRIVATE, setOf("calendar"))
        val call = ResolvedCall(taskId, stepId, s, """{"url":"https://example.com"}""", privLabel, "h", "k1", true)
        val res = gate.decide(call, step(), baseEnv())
        assertEquals(AskReason.EXFIL_RISK, (res as PolicyDecision.Ask).reason)
    }

    @Test
    fun `external data flowing to network egress asks ATTACKER_CONTROLLED`() {
        val s = spec(name = "web.fetch", risk = RiskTier.READ, egress = Egress.NETWORK)
        val extLabel = Label(Trust.EXTERNAL, Sensitivity.PUBLIC, setOf("web"))
        val call = ResolvedCall(taskId, stepId, s, """{"url":"https://example.com"}""", extLabel, "h", "k1", false)
        val res = gate.decide(call, step(), baseEnv())
        assertEquals(AskReason.ATTACKER_CONTROLLED_DESTINATION_OR_PAYLOAD, (res as PolicyDecision.Ask).reason)
    }

    @Test
    fun `literal user URL on web fetch is allowed`() {
        val s = spec(name = "web.fetch", risk = RiskTier.READ, egress = Egress.NETWORK)
        val call = ResolvedCall(taskId, stepId, s, """{"url":"https://unknown.org/events"}""", Label.USER_PUBLIC, "h", "k1", hasLiteralUserUrl = true)
        val res = gate.decide(call, step(), baseEnv())
        assertTrue(res is PolicyDecision.Allow)
    }

    @Test
    fun `reversible action returns AllowWithUndo`() {
        val s = spec(name = "reminder.create", risk = RiskTier.REVERSIBLE, egress = Egress.NONE)
        val call = ResolvedCall(taskId, stepId, s, """{"title":"hi"}""", Label.USER_PUBLIC, "h", "k1")
        val res = gate.decide(call, step("reminder.create", RiskTier.REVERSIBLE), baseEnv())
        assertTrue(res is PolicyDecision.AllowWithUndo)
    }
}

package tests;
import campusdispatch.AuditLog;

public class TestAuditLog {
	public static void main(String[] args) {
		AuditLog auditLog = new AuditLog();

		System.out.println("Testing empty audit log:");
		auditLog.displayLog();

		System.out.println("\nAdding audit events:");

		auditLog.logEvent("Request R1 was created.");
		auditLog.logEvent("Vehicle V1 was assigned to request R1.");
		auditLog.logEvent("Request R1 was completed.");

		auditLog.displayLog();

		System.out.println("\nDisplaying events in reverse:");
		auditLog.displayLogReverse();

		System.out.println(
		        "\nTotal events: " + auditLog.getEventCount()
		);
	}
}

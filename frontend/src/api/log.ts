export interface LogEntry {
  id: string;
  orderId: string;
  action: string;
  operatorId: string;
  operatorRole: string;
  timestamp: string;
  details?: string;
}

const mockLogs: LogEntry[] = [];

export function logOrderAction(
  orderId: string,
  action: string,
  operatorId: string,
  operatorRole: string,
  details?: string
) {
  const entry: LogEntry = {
    id: 'LOG-' + Date.now(),
    orderId,
    action,
    operatorId,
    operatorRole,
    timestamp: new Date().toISOString(),
    details
  };
  mockLogs.push(entry);
  console.log('[Order Log]', entry);
}

export function getOrderLogs(orderId: string): LogEntry[] {
  return mockLogs.filter(log => log.orderId === orderId);
}

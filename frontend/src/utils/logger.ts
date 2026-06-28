import { type SystemLogEntity } from '@/api/admin';
import { useAuthStore } from '@/stores/auth';

const MOCK_LOGS_KEY = 'mock_admin_logs';

export type LogLevel = 'info' | 'warning' | 'error';

export const LoggerService = {
  log(level: LogLevel, module: string, action: string, message: string) {
    // Get current user if possible
    let operator = 'Guest';
    try {
      // Note: We avoid direct store usage here if it causes circular deps, 
      // but usually dynamic import or checking localStorage works.
      // For simplicity, we'll try to read from localStorage 'user' if store isn't ready,
      // or just default to Guest.
      const userStr = localStorage.getItem('user');
      if (userStr) {
        const user = JSON.parse(userStr);
        operator = user.username || user.account || 'Unknown';
      }
    } catch (e) {
      console.warn('Failed to get operator for log', e);
    }

    const newLog: SystemLogEntity = {
      id: `log-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`,
      level,
      module,
      action,
      message,
      operator,
      timestamp: new Date().toLocaleString()
    };

    // Read existing logs
    const storedLogs = localStorage.getItem(MOCK_LOGS_KEY);
    let logs: SystemLogEntity[] = storedLogs ? JSON.parse(storedLogs) : [];
    
    // Add new log to the beginning
    logs.unshift(newLog);
    
    // Limit log size to prevent localStorage overflow (e.g., keep last 500)
    if (logs.length > 500) {
      logs = logs.slice(0, 500);
    }

    // Save back
    localStorage.setItem(MOCK_LOGS_KEY, JSON.stringify(logs));
  },

  info(module: string, action: string, message: string) {
    this.log('info', module, action, message);
  },

  warn(module: string, action: string, message: string) {
    this.log('warning', module, action, message);
  },

  error(module: string, action: string, message: string) {
    this.log('error', module, action, message);
  }
};

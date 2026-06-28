/**
 * Password validation and strength estimation utilities
 */

export interface PasswordValidationResult {
  isValid: boolean
  errors: string[]
}

export interface PasswordStrength {
  score: number // 0-4
  label: string
  color: string
}

// Common weak passwords to blacklist
const WEAK_PASSWORDS = [
  '123456',
  'password',
  '12345678',
  '123456789',
  '1234567890',
  'qwerty',
  'admin123',
]

/**
 * Validates password against strict complexity rules
 * @param password The password to validate
 * @param username Optional username to check for inclusion in password
 */
export function validatePassword(password: string, username?: string): PasswordValidationResult {
  const errors: string[] = []

  if (!password) {
    return { isValid: false, errors: ['user.password.validation.empty'] }
  }

  // 1. Length check (at least 12 characters)
  if (password.length < 12) {
    errors.push('user.password.validation.length')
  }

  // 2. Character types check (Upper, Lower, Number, Special)
  const hasUpper = /[A-Z]/.test(password)
  const hasLower = /[a-z]/.test(password)
  const hasNumber = /[0-9]/.test(password)
  const hasSpecial = /[^A-Za-z0-9]/.test(password)

  if (!hasUpper || !hasLower || !hasNumber || !hasSpecial) {
    errors.push('user.password.validation.complexity')
  }

  // 3. Weak password check
  if (WEAK_PASSWORDS.includes(password.toLowerCase())) {
    errors.push('user.password.validation.weak')
  }

  // 4. Continuous/Repeated characters check
  // Check for 3 or more repeated characters (e.g., 'aaa')
  if (/(.)\1\1/.test(password)) {
    errors.push('user.password.validation.repeated')
  }
  
  // Check for 3 or more sequential characters (e.g., '123', 'abc') - simplistic check
  // This is complex to do perfectly for all charsets, but we can do a basic one for ASCII
  if (hasSequentialChars(password, 3)) {
     errors.push('user.password.validation.sequential')
  }

  // 5. Username check
  if (username && password.toLowerCase().includes(username.toLowerCase())) {
    errors.push('user.password.validation.username')
  }

  return {
    isValid: errors.length === 0,
    errors
  }
}

function hasSequentialChars(str: string, minLength: number): boolean {
  if (str.length < minLength) return false
  
  const lowerStr = str.toLowerCase()
  for (let i = 0; i <= lowerStr.length - minLength; i++) {
    const slice = lowerStr.slice(i, i + minLength)
    if (isSequential(slice)) return true
    if (isSequential(slice.split('').reverse().join(''))) return true // Check reverse sequence too
  }
  return false
}

function isSequential(str: string): boolean {
  const codePoints = str.split('').map(c => c.charCodeAt(0))
  for (let i = 0; i < codePoints.length - 1; i++) {
    if (codePoints[i + 1] !== codePoints[i] + 1) {
      return false
    }
  }
  return true
}

/**
 * Calculates password strength score (0-4)
 */
export function calculatePasswordStrength(password: string): PasswordStrength {
  let score = 0
  
  if (!password) {
    return { score: 0, label: 'user.password.strengthLevels.none', color: '#e5e7eb' }
  }

  // Base score for length
  if (password.length >= 8) score += 1
  if (password.length >= 12) score += 1

  // Complexity bonuses
  const hasUpper = /[A-Z]/.test(password)
  const hasLower = /[a-z]/.test(password)
  const hasNumber = /[0-9]/.test(password)
  const hasSpecial = /[^A-Za-z0-9]/.test(password)

  const typeCount = [hasUpper, hasLower, hasNumber, hasSpecial].filter(Boolean).length
  
  if (typeCount >= 3) score += 1
  if (typeCount === 4) score += 1

  // Penalties
  if (/(.)\1\1/.test(password)) score = Math.max(0, score - 1)
  
  // Map score to label/color
  if (score <= 1) return { score: 1, label: 'user.password.strengthLevels.weak', color: '#ef4444' } // Red
  if (score === 2) return { score: 2, label: 'user.password.strengthLevels.medium', color: '#eab308' } // Yellow
  if (score === 3) return { score: 3, label: 'user.password.strengthLevels.strong', color: '#3b82f6' } // Blue
  return { score: 4, label: 'user.password.strengthLevels.veryStrong', color: '#22c55e' } // Green
}

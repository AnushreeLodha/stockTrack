export function useAuth() {
  const isValidEmail = (email: string): boolean => {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)
  }

  const validatePassword = (password: string): string => {
    if (password.length < 6) {
      return 'Password must be at least 6 characters.'
    }
    return ''
  }

  const validateConfirmPassword = (
    password: string,
    confirmPassword: string
  ): string => {
    if (password !== confirmPassword) {
      return 'Passwords do not match.'
    }
    return ''
  }

  return {
    isValidEmail,
    validatePassword,
    validateConfirmPassword
  }
}
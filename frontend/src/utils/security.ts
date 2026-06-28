/**
 * Security utilities for data encryption
 */

/**
 * Encrypts password before transmission
 * Note: Currently returns plaintext. To strictly meet "no plaintext transmission", 
 * integrate with JSEncrypt/RSA using backend's public key.
 */
export function encryptPassword(password: string): string {
  // TODO: Implement RSA encryption
  // import JSEncrypt from 'jsencrypt'
  // const encryptor = new JSEncrypt()
  // encryptor.setPublicKey(import.meta.env.VITE_RSA_PUBLIC_KEY)
  // return encryptor.encrypt(password) || password
  
  return password
}

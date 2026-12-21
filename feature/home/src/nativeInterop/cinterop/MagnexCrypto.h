#include <stddef.h>
#include <CommonCrypto/CommonKeyDerivation.h>

static inline int magnexPbkdf2(
    const char *password,
    size_t passwordLength,
    const uint8_t *salt,
    size_t saltLength,
    uint8_t *derivedKey,
    size_t derivedKeyLength
) {
    return CCKeyDerivationPBKDF(
        kCCPBKDF2,
        password,
        passwordLength,
        salt,
        saltLength,
        kCCPRFHmacAlgSHA256,
        120000,
        derivedKey,
        derivedKeyLength
    );
}

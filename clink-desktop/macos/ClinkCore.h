#include <stdbool.h>
#include <stddef.h>
#include <stdint.h>

#pragma clang assume_nonnull begin

#define CLINK_EVENT_QR 1
#define CLINK_EVENT_WAITING 2
#define CLINK_EVENT_CONNECTED 3
#define CLINK_EVENT_DISCONNECTED 4
#define CLINK_EVENT_REVOKED 5
#define CLINK_EVENT_ERROR 6

typedef struct {
    bool (*cancelled)(uintptr_t context);
    void (*event)(uintptr_t context, uint32_t event, const uint8_t *bytes, size_t length);
    uint32_t (*sequence)(uintptr_t context);
    size_t (*read_text)(uintptr_t context, uint8_t *output, size_t capacity);
    // Returns 0 on success, 1 if the clipboard changed, and -1 on failure.
    int32_t (*write_text)(uintptr_t context, const uint8_t *bytes, size_t length,
                          uint32_t expected, uint32_t *sequence);
} ClinkCallbacks;

// Returns 1 if paired, 0 if unpaired, and -1 if the pairing could not be read.
int32_t clink_macos_pairing_saved(void);

// Blocks until the operation finishes. Call on a worker thread.
bool clink_macos_run(bool pair, const char *name, uintptr_t context, ClinkCallbacks callbacks);

#pragma clang assume_nonnull end

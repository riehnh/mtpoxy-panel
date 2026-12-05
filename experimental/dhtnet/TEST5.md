# DHTNet test5

Fixes UTF-8/Windows-1251 mojibake in the Android manifest label and DhtService.
Russian strings are validated in the compiled APK DEX, and aapt confirms the
application label is Ёкси.

Fresh identities reproduced the phone timeout on the Linux diagnostic host:
DHT request put succeeded, but the old server did not answer. Preloading the
same CA-verified public client certificate into the server certificate store
and restarting the experimental node made the same client complete TLS, SOCKS
and a real Telegram resPQ nonce check. Existing issued public certificates
were loaded on the test VPS; no private key was published.

The client bridge now additionally publishes its signed public certificate
at its legacy SHA-1 key ID, for the installed older OpenDHT server. Modern
long-key publication and all certificate/trust checks remain enabled.
Phone NAT traversal still requires a user test; this is not a stable release.

Validation: after legacy publication, a completely new identity absent from the
server cache completed TLS, SOCKS and Telegram resPQ without restarting the server
or adding its certificate manually (32.9 seconds, 28 MB peak memory).
Android workflow 47423106164; host 47423106306; bridge e1a839c5429420967f36a781183a752d9ddd9a62.

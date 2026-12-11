# Offset and hidden-setting fixtures

`kotlin-core/fixtures/generate_offsets.py` writes these files with the real Python reader:

| File | What it holds |
| --- | --- |
| `offsets_built.json.gz` | every tagged property in `built.sav`: path, type, start, end, length, sha256, raw bytes |
| `offsets_empty.json.gz` | the same for `empty.sav` |
| `hidden_built.json.gz` | the settings the catalogue shows, the ones it hides, and the hidden keys still in `built.sav` |
| `hidden_empty.json.gz` | the same for `empty.sav` |
| `offsets_real.json.gz` | the same walk for the real file, offsets and hashes only |
| `hidden_real.json.gz` | the same lists for the real file |

`OffsetsTest` walks the same files with the Kotlin reader and compares the text byte for byte.

## The real file

The real file is a person's own Xbox save. It holds their Epic account id and display name, so it
is never committed. To run the real-file tests:

1. Decode the base64 copy you were given:

   ```
   base64 -d ClientSettingsXSX.Sav.b64 > kotlin-core/fixtures/real/ClientSettingsXSX.Sav
   ```

   The file must be 24409 bytes with sha256
   `179e67fc976a6311c0c37cdb7d8f07d387dddbf29688cce737572e318e49fd01`.

2. Write the fixtures:

   ```
   python3 kotlin-core/fixtures/generate_offsets.py
   ```

3. Run the tests:

   ```
   gradle -p kotlin-core build
   ```

`kotlin-core/fixtures/real/` is in `.gitignore`, and so are `*.Sav` and `*.Sav.b64`. The fixtures
that step 2 writes hold offsets, lengths and sha256 hashes only, never the account id or the
display name, so they are safe to commit. Without the real file, step 2 leaves `offsets_real` and
`hidden_real` out and the real-file tests skip themselves.

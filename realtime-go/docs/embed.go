package docs

import _ "embed"

// AsyncAPISpec chứa file asyncapi.json được sinh tự động từ internal/domain lúc build.
//
//go:embed asyncapi.json
var AsyncAPISpec []byte

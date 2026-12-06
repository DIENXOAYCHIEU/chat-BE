package auth

import (
	"errors"
	"strings"

	"github.com/golang-jwt/jwt/v5"
)

type Claims struct {
	UserID int64  `json:"userId"`
	Email  string `json:"email"`
	Role   string `json:"role"`
	jwt.RegisteredClaims
}

type JWTVerifier struct {
	secret []byte
}

func NewJWTVerifier(secret string) *JWTVerifier {
	return &JWTVerifier{
		secret: []byte(secret),
	}
}

func (v *JWTVerifier) Verify(rawToken string) (*Claims, error) {
	tokenStr := strings.TrimSpace(strings.TrimPrefix(rawToken, "Bearer "))
	if tokenStr == "" {
		return nil, errors.New("missing access token")
	}

	claims := &Claims{}
	token, err := jwt.ParseWithClaims(
		tokenStr,
		claims,
		func(token *jwt.Token) (any, error) {
			return v.secret, nil
		},
		jwt.WithValidMethods([]string{"HS256", "HS384", "HS512"}),
	)
	if err != nil || !token.Valid {
		return nil, errors.New("invalid or expired access token")
	}

	if strings.TrimSpace(claims.Subject) == "" {
		return nil, errors.New("token subject is empty")
	}
	if strings.TrimSpace(claims.Role) == "" {
		return nil, errors.New("only access tokens with role claim are allowed for websocket")
	}

	return claims, nil
}

package io.github.forgestove.create_cyber_goggles.content.factoryPanel;
public class ExpressionParser {
	public static boolean isAllowed(String text) {
		return text != null && text.chars().allMatch(c -> isAllowedChar((char) c));
	}
	public static boolean isAllowedChar(char c) {
		return c >= '0' && c <= '9' || c == '.' || "+-*/%^xX×÷() ".indexOf(c) >= 0;
	}
	public static Long evaluate(String text) {
		Double value = evaluateDouble(text);
		return value == null ? null : Math.round(value);
	}
	public static Double evaluateDouble(String text) {
		if (text == null || text.isBlank()) return null;
		double value = new Parser(text).parse();
		return Double.isFinite(value) ? value : null;
	}
	private static final class Parser {
		private static final int MAX_DEPTH = 64;
		private final String text;
		private int index;
		private int depth;
		private Parser(String text) {
			this.text = text;
		}
		private static boolean isDigit(char c) {
			return c >= '0' && c <= '9';
		}
		private double parse() {
			double value = expression();
			skipSpaces();
			return index == text.length() ? value : Double.NaN;
		}
		private double expression() {
			double value = term();
			while (true) if (consume('+')) value += term();
			else if (consume('-')) value -= term();
			else return value;
		}
		private double term() {
			double value = unary();
			while (true) if (consume('*') || consume('x') || consume('X') || consume('×')) value *= unary();
			else if (consume('/') || consume('÷')) {
				double divisor = unary();
				if (divisor == 0) return Double.NaN;
				value /= divisor;
			} else if (consume('%')) {
				double divisor = unary();
				if (divisor == 0) return Double.NaN;
				value %= divisor;
			} else if (nextIsOpenParen()) value *= unary();
			else return value;
		}
		private double unary() {
			var sign = 1;
			while (true) if (consume('-')) sign = -sign;
			else if (!consume('+')) return sign * power();
		}
		private double power() {
			double value = primary();
			if (consume('^')) {
				if (++depth > MAX_DEPTH) return Double.NaN;
				try {
					return Math.pow(value, unary());
				} finally {
					depth--;
				}
			}
			return value;
		}
		private double primary() {
			if (consume('(')) {
				if (++depth > MAX_DEPTH) return Double.NaN;
				try {
					double value = expression();
					return consume(')') ? value : Double.NaN;
				} finally {
					depth--;
				}
			}
			int start = index;
			while (index < text.length() && (isDigit(text.charAt(index)) || text.charAt(index) == '.')) index++;
			if (start == index) return Double.NaN;
			try {
				return Double.parseDouble(text.substring(start, index));
			} catch (NumberFormatException e) {
				return Double.NaN;
			}
		}
		private boolean consume(char c) {
			skipSpaces();
			if (index >= text.length() || text.charAt(index) != c) return false;
			index++;
			return true;
		}
		private boolean nextIsOpenParen() {
			skipSpaces();
			return index < text.length() && text.charAt(index) == '(';
		}
		private void skipSpaces() {
			while (index < text.length() && text.charAt(index) == ' ') index++;
		}
	}
}

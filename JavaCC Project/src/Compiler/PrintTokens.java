import java.io.*;

public class PrintTokens {
    public static void main(String[] args) throws Exception {
        if (args.length == 0) {
            System.out.println("Usage: java PrintTokens <input-file>");
            return;
        }
        
        FileInputStream fis = new FileInputStream(args[0]);
        JavaCompilerTokenManager tokenManager = new JavaCompilerTokenManager(new SimpleCharStream(fis));
        
        System.out.println("\n========== TOKENS ==========");
        System.out.printf("%-15s %-20s %-10s %-10s\n", "Token Type", "Token Value", "Line", "Column");
        System.out.println("=".repeat(60));
        
        Token token;
        while ((token = tokenManager.getNextToken()).kind != JavaCompilerConstants.EOF) {
            String tokenType = getTokenName(token.kind);
            String tokenValue = token.image;
            int line = token.beginLine;
            int column = token.beginColumn;
            
            System.out.printf("%-15s %-20s %-10d %-10d\n", 
                tokenType, tokenValue, line, column);
        }
        
        System.out.println("=".repeat(60));
        System.out.println("End of tokens.\n");
        fis.close();
    }
    
    private static String getTokenName(int kind) {
        switch(kind) {
            case JavaCompilerConstants.INT: return "INT";
            case JavaCompilerConstants.BOOLEAN: return "BOOLEAN";
            case JavaCompilerConstants.DOUBLE: return "DOUBLE";
            case JavaCompilerConstants.FLOAT: return "FLOAT";
            case JavaCompilerConstants.LONG: return "LONG";
            case JavaCompilerConstants.SHORT: return "SHORT";
            case JavaCompilerConstants.IF: return "IF";
            case JavaCompilerConstants.ELSE: return "ELSE";
            case JavaCompilerConstants.WHILE: return "WHILE";
            case JavaCompilerConstants.FOR: return "FOR";
            case JavaCompilerConstants.RETURN: return "RETURN";
            case JavaCompilerConstants.IDENTIFIER: return "IDENTIFIER";
            case JavaCompilerConstants.INTEGER_LITERAL: return "INT_LITERAL";
            case JavaCompilerConstants.FLOAT_LITERAL: return "FLOAT_LITERAL";
            case JavaCompilerConstants.BOOLEAN_TRUE: return "BOOL_TRUE";
            case JavaCompilerConstants.BOOLEAN_FALSE: return "BOOL_FALSE";
            case JavaCompilerConstants.ASSIGN: return "ASSIGN";
            case JavaCompilerConstants.PLUS: return "PLUS";
            case JavaCompilerConstants.MINUS: return "MINUS";
            case JavaCompilerConstants.MUL: return "MULTIPLY";
            case JavaCompilerConstants.DIV: return "DIVIDE";
            case JavaCompilerConstants.LT: return "LESS_THAN";
            case JavaCompilerConstants.GT: return "GREATER_THAN";
            case JavaCompilerConstants.EQ: return "EQUALS";
            case JavaCompilerConstants.AND: return "AND";
            case JavaCompilerConstants.OR: return "OR";
            case JavaCompilerConstants.NOT: return "NOT";
            case JavaCompilerConstants.SEMI: return "SEMICOLON";
            case JavaCompilerConstants.LPAREN: return "LEFT_PAREN";
            case JavaCompilerConstants.RPAREN: return "RIGHT_PAREN";
            case JavaCompilerConstants.LBRACE: return "LEFT_BRACE";
            case JavaCompilerConstants.RBRACE: return "RIGHT_BRACE";
            default: return "UNKNOWN";
        }
    }
}
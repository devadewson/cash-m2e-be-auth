package com.m2e.authetication.consts;

public enum Code200ResultType implements FrontEndBiz {
    DEFAULT {
        @Override
        public String getCode(final String defaultCode){
            return defaultCode;
        }
    },
    PASSWORD_IS_EXPIRED {
        @Override
        public String getCode(final String defaultCode){
            return BizErrorCode.CFOAUTH1025.getValue();
        }
    },
    RESET_PASSWORD_REQUIRED{
        public String getCode(final String defaultCode){
            return BizErrorCode.CFOAUTH1042.getValue();
        }
    },

}

interface FrontEndBiz {
    String getCode(String defaultCode);
}
